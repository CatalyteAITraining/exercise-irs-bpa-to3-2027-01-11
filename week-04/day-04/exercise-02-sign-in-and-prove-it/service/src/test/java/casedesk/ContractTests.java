package casedesk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.nio.file.Files;
import java.nio.file.Path;

import com.networknt.schema.Error;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.dialect.Dialects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.dataformat.yaml.YAMLMapper;

/**
 * Supplied. Sends six fixed requests and compares each answer with your words in openapi.yaml.
 * It says what does not agree. You do not need to read the code below the six tests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class ContractTests {

    private static final String PATH = "/api/cases/{caseId}/penalties";
    private static final String LATE = """
            {"unpaidTax": 1480.00, "dueOn": "2026-04-15", "paidOn": "2026-07-02", "workerNo": "W15",
             "note": "Paid in full by check. No agreement was in place."}""";
    private static final String ON_TIME = LATE.replace("2026-07-02", "2026-04-15");

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void startWithNoPenalties() {
        jdbc.sql("DELETE FROM case_note").update();
        jdbc.sql("DELETE FROM late_payment_penalty").update();
    }

    @Test
    void answers201WhenThePenaltyIsRecorded() throws Exception {
        assertMatchesContract(201, send(1050, LATE));
    }

    @Test
    void answers400WhenTheBodyCannotBeRead() throws Exception {
        assertMatchesContract(400, send(1050, "{\"unpaidTax\": "));
    }

    @Test
    void answers404WhenTheCaseIsUnknown() throws Exception {
        assertMatchesContract(404, send(9999, LATE));
    }

    @Test
    void answers409WhenTheCaseIsClosed() throws Exception {
        assertMatchesContract(409, send(1052, LATE));
    }

    @Test
    void answers409WhenThePenaltyExists() throws Exception {
        send(1051, LATE);
        assertMatchesContract(409, send(1051, LATE));
    }

    @Test
    void answers422WhenThePaymentWasNotLate() throws Exception {
        assertMatchesContract(422, send(1046, ON_TIME));
    }

    private MockHttpServletResponse send(int caseId, String body) throws Exception {
        return mvc.perform(post(PATH, caseId).contentType(MediaType.APPLICATION_JSON).content(body)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andReturn().getResponse();
    }

    private static void assertMatchesContract(int status, MockHttpServletResponse answer) throws Exception {
        String body = answer.getContentAsString();
        assertEquals(status, answer.getStatus(), "The service's own status is wrong. It answered: " + body + "\n");

        JsonNode contract = readContract();
        JsonNode request = contract.path("paths").path(PATH).path("post");
        if (request.isMissingNode()) {
            fail("openapi.yaml does not describe POST " + PATH + ". Add that path under paths, with post under it.");
        }
        JsonNode answers = request.path("responses");
        if (!answers.has("" + status)) {
            fail("The service answered " + status + ", but openapi.yaml describes only " + answers.propertyNames()
                    + " for POST " + PATH + ".");
        }
        String place = "openapi.yaml, answer " + status + " of POST " + PATH + ": ";
        JsonNode described = follow(contract, answers.path("" + status), place);
        if (described.path("description").asString("").isBlank()) {
            fail(place + "its description is empty. Say in a few words when a caller gets this answer.");
        }
        String type = MediaType.parseMediaType(answer.getContentType()).removeQualityValue().toString();
        String sent = type.split(";")[0];
        JsonNode schema = described.path("content").path(sent).path("schema");
        if (schema.isMissingNode()) {
            fail(place + "the service sent " + sent + ", and no schema is given for it. Described: "
                    + described.path("content").propertyNames() + ".");
        }
        assertBodyFits(contract, schema, body, place);
    }

    private static void assertBodyFits(JsonNode contract, JsonNode schema, String body, String place) {
        JsonNode properties = follow(contract, schema, place).path("properties");
        if (properties.isEmpty()) {
            fail(place + "its schema lists no properties. Name each field of the answer and its type.");
        }
        JsonNode sent = new YAMLMapper().readTree(body);
        // The references in a schema start at the top of the file, so the schema takes components with it.
        ObjectNode whole = schema.deepCopy().asObject();
        whole.set("components", contract.path("components"));
        StringBuilder problems = new StringBuilder();
        for (Error error : SchemaRegistry.withDialect(Dialects.getOpenApi30()).getSchema(whole).validate(sent)) {
            String field = error.getInstanceLocation().toString().replaceFirst("^/", "");
            problems.append("\n  - ").append(field.isEmpty() ? "" : field + ": ").append(error.getMessage());
        }
        for (String field : sent.propertyNames()) {
            if (!properties.has(field)) {
                problems.append("\n  - the answer has the field '").append(field).append("', and the schema does not name it");
            }
        }
        if (!problems.isEmpty()) {
            fail(place + "the answer does not fit its schema." + problems + "\nThe service sent: " + body);
        }
    }

    /** Goes to where a $ref points, or stays when there is none. */
    private static JsonNode follow(JsonNode contract, JsonNode node, String place) {
        if (!node.has("$ref")) {
            return node;
        }
        String reference = node.path("$ref").asString();
        JsonNode target = reference.startsWith("#/") ? contract.at(reference.substring(1)) : contract.at("/none");
        if (target.isMissingNode()) {
            fail(place + "$ref points at " + reference + ", and nothing is there.");
        }
        return follow(contract, target, place);
    }

    private static JsonNode readContract() throws Exception {
        try {
            return new YAMLMapper().readTree(Files.readString(Path.of("openapi.yaml")));
        } catch (JacksonException e) {
            return fail("openapi.yaml is not good YAML near line " + e.getLocation().getLineNr()
                    + ". Look at the spaces at the start of the line, and for a missing : or quote.");
        }
    }
}
