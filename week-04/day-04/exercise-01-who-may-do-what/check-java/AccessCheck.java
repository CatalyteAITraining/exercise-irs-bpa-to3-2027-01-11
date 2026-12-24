package casedesk.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.Set;
import java.util.TreeSet;

import casedesk.TestDatabase;
import org.junit.jupiter.api.Test;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Used by check.mjs, on a copy of the service. It sends requests of its own, then runs your AccessTests under other rules than yours. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
class AccessCheck {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    private int ask(MockHttpServletRequestBuilder request, String role) throws Exception {
        if (role != null) {
            request.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role)));
        }
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    private void expect(MockHttpServletRequestBuilder request, String role, int status) throws Exception {
        assertEquals(status, ask(request, role), role);
    }

    private static MockHttpServletRequestBuilder open(String issue) {
        return post("/api/cases").contentType(MediaType.APPLICATION_JSON)
                .content("{\"returnNo\": \"R-1003\", \"issue\": \"" + issue + "\", \"balanceDue\": 5}");
    }

    private MockHttpServletRequestBuilder penalty() {
        jdbc.sql("DELETE FROM case_note").update();
        jdbc.sql("DELETE FROM late_payment_penalty").update();
        return post("/api/cases/1050/penalties").contentType(MediaType.APPLICATION_JSON).content("""
                {"unpaidTax": 1480.00, "dueOn": "2026-04-15", "paidOn": "2026-07-02", "workerNo": "W15", "note": "Paid."}""");
    }

    @Test
    void nobody() throws Exception {
        expect(get("/api/cases"), null, 401);
        expect(get("/api/cases/1050"), null, 401);
        expect(open("check nobody"), null, 401);
        expect(penalty(), null, 401);
        expect(get("/api/reports/open-cases-by-office"), null, 401);
    }

    @Test
    void workerMay() throws Exception {
        expect(get("/api/cases"), "WORKER", 200);
        expect(get("/api/cases/1050"), "WORKER", 200);
        expect(open("check worker"), "WORKER", 201);
    }

    @Test
    void workerMayNot() throws Exception {
        expect(penalty(), "WORKER", 403);
        expect(get("/api/reports/open-cases-by-office"), "WORKER", 403);
    }

    @Test
    void supervisorMay() throws Exception {
        expect(get("/api/cases"), "SUPERVISOR", 200);
        expect(get("/api/cases/1050"), "SUPERVISOR", 200);
        expect(open("check supervisor"), "SUPERVISOR", 201);
        expect(penalty(), "SUPERVISOR", 201);
        expect(get("/api/reports/open-cases-by-office"), "SUPERVISOR", 200);
    }

    /** The names of the tests in AccessTests that fail under these rules, or with null under your own. */
    private static Set<String> failing(String rules) {
        OtherRules.now = rules;
        Set<String> failed = new TreeSet<>();
        int[] count = {0};
        try {
            LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request().selectors(selectClass(AccessTests.class)).build();
            LauncherFactory.create().execute(request, new TestExecutionListener() {
                @Override
                public void executionFinished(TestIdentifier test, TestExecutionResult result) {
                    count[0] += test.isTest() ? 1 : 0;
                    if (result.getStatus() != TestExecutionResult.Status.SUCCESSFUL) {
                        failed.add(test.getDisplayName());
                    }
                }
            });
        } finally {
            OtherRules.now = null;
        }
        assertTrue(count[0] > 0, "AccessTests has no test");
        return failed;
    }

    @Test
    void theirTestsPass() {
        assertEquals(Set.of(), failing(null));
    }

    @Test
    void theirTestsNoticeAnybody() {
        assertTrue(!failing("nobody needs a sign-in").isEmpty());
    }

    @Test
    void theirTestsNoticeAWorker() {
        // Here only the worker's test can fail. One that names another role, or none, does not.
        assertTrue(!failing("a worker may do it too").isEmpty());
    }

    @Test
    void theirTestsNoticeNoSupervisor() {
        assertTrue(!failing("no supervisor may do it").isEmpty());
    }
}
