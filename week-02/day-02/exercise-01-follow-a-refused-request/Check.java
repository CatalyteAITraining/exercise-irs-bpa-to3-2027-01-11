import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The exercise's check. In the exercise folder, run: java Check.java
 *
 * It reads trace.md and changes nothing. It looks for the parts, their order, the form of the two
 * messages and an answer after each label. It does not judge your reasons. It prints "Not yet: N left."
 * and one line for each step left, or a "Done:" line. You do not need to read this code.
 */
public class Check {

    static final String FOLDER = "week-02/day-02/exercise-01-follow-a-refused-request";
    static final List<String> ORDER = List.of("browser", "controller", "service", "repository", "database",
            "repository", "service", "controller", "browser");
    static final Map<String, String> NAMES = Map.of("200", "OK", "201", "Created", "400", "Bad Request",
            "404", "Not Found", "409", "Conflict", "500", "Internal Server Error", "503", "Service Unavailable");
    static final List<String> left = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        Path file = Path.of("trace.md");
        if (!Files.exists(file)) {
            System.out.println("Not yet: there is no trace.md here. Run this check in the folder " + FOLDER
                    + ", as: java Check.java. If you deleted the file, run this in the course folder: python3 reset.py "
                    + FOLDER);
            System.exit(1);
        }
        String text = Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n");
        step(1, drawing(section(text, "Step 1")));
        step(2, list(section(text, "Step 2")));
        step(3, messages(section(text, "Step 3")));
        step(4, layer(section(text, "Step 4")));
        step(5, places(section(text, "Step 5")));
        step(6, tradeOff(section(text, "Step 6")));
        String early = early(section(text, "Finished early?"));
        if (!left.isEmpty()) {
            System.out.println("Not yet: " + left.size() + " left.");
            left.forEach(line -> System.out.println("- " + line));
            System.exit(1);
        }
        System.out.println("Done: the parts, their order and both messages are in place. Keep trace.md for the recap.");
        System.out.println(early);
    }

    static void step(int number, String problem) {
        if (problem != null) {
            left.add("Step " + number + ": " + problem);
        }
    }

    /** The text under the heading that starts with this title, up to the next heading of its level. */
    static String section(String text, String title) {
        StringBuilder found = null;
        boolean fence = false;
        for (String line : text.split("\n", -1)) {
            if (line.strip().startsWith("```")) {
                fence = !fence;
            }
            if (!fence && line.startsWith("## ")) {
                if (found != null) {
                    break;
                }
                if (line.substring(3).strip().startsWith(title)) {
                    found = new StringBuilder();
                    continue;
                }
            }
            if (found != null) {
                found.append(line).append('\n');
            }
        }
        return found == null ? null : found.toString();
    }

    static String gone(String heading) {
        return "the heading \"## " + heading + "\" is gone from trace.md. Put it back as it was supplied.";
    }

    static List<String> blocks(String section) {
        List<String> blocks = new ArrayList<>();
        Matcher m = Pattern.compile("(?ms)^\\s*```[^\\n]*\\n(.*?)^\\s*```\\s*$").matcher(section);
        while (m.find()) {
            blocks.add(m.group(1));
        }
        return blocks;
    }

    static String drawing(String s) {
        if (s == null) {
            return gone("Step 1. The drawing");
        }
        String drawing = s.replace("```text", "").replace("```", "").toLowerCase(Locale.ROOT);
        if (drawing.isBlank()) {
            return "the drawing is empty.";
        }
        List<String> missing = new ArrayList<>();
        for (String name : List.of("browser", "application server", "controller", "service", "repository", "database")) {
            if (!drawing.contains(name)) {
                missing.add(name);
            }
        }
        return missing.isEmpty() ? null : "the drawing does not name: " + String.join(", ", missing) + ".";
    }

    static String list(String s) {
        if (s == null) {
            return gone("Step 2. There and back");
        }
        List<String> places = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        Matcher m = Pattern.compile("(?m)^\\s*(\\d+)[.)]\\s*([^\\n]*)$").matcher(s);
        while (m.find()) {
            String[] parts = m.group(2).split(":", 2);
            places.add(clean(parts[0]).replaceFirst("^the ", ""));
            texts.add(parts.length < 2 ? "" : parts[1].strip());
        }
        if (places.isEmpty() || (places.size() == 1 && texts.get(0).isEmpty())) {
            return "the list is not written yet.";
        }
        for (int i = 0; i < places.size(); i++) {
            if (!ORDER.contains(places.get(i))) {
                return "line " + (i + 1) + " starts with \"" + places.get(i) + "\". Start it with one of browser, "
                        + "controller, service, repository, database, then a colon.";
            }
            if (words(texts.get(i)) < 2) {
                return "line " + (i + 1) + " (" + places.get(i) + ") does not say what happens there.";
            }
        }
        for (int i = 0; i < Math.min(places.size(), ORDER.size()); i++) {
            if (!places.get(i).equals(ORDER.get(i))) {
                return "line " + (i + 1) + " is " + places.get(i) + ". Each place calls only the one below it, and the "
                        + "answer comes back the same way. Which place is next after line " + i + "?";
            }
        }
        return places.size() == ORDER.size() ? null : "the list has " + places.size()
                + " lines. It has nine: down to the database, and back to the browser.";
    }

    static String messages(String s) {
        if (s == null) {
            return gone("Step 3. The two messages");
        }
        List<String> blocks = blocks(s);
        if (blocks.size() != 2) {
            return "there should be two messages, each between two lines of three backticks. Found " + blocks.size() + ".";
        }
        if (blocks.get(0).isBlank()) {
            return "the request is not written yet.";
        }
        String problem = request(blocks.get(0));
        if (problem != null) {
            return "the request: " + problem;
        }
        if (blocks.get(1).isBlank()) {
            return "the response is not written yet.";
        }
        problem = response(blocks.get(1));
        return problem == null ? null : "the response: " + problem;
    }

    static String request(String message) {
        String first = firstLine(message);
        String[] parts = first.split("\\s+");
        if (parts.length != 3 || !parts[2].startsWith("HTTP/")) {
            return "its first line should hold a method, a path and HTTP/1.1. It is: " + first;
        }
        if (!parts[0].equals("POST")) {
            return "the method is " + parts[0] + ". Which method records a payment? See exchanges/2-record-a-payment.txt.";
        }
        if (!parts[1].equals("/cases/9042/payments")) {
            return "the path is " + parts[1] + ". It should name case 9042 and its payments, in the form of "
                    + "exchanges/2-record-a-payment.txt.";
        }
        if (header(message, "Authorization") == null) {
            return "no header says who is asking. See the third line of each request in exchanges/.";
        }
        String problem = json(message);
        if (problem != null) {
            return problem;
        }
        if (!body(message).matches("(?s)\\{\\s*\"amount\"\\s*:\\s*\"250\\.00\"\\s*}")) {
            return "the body should be the amount 250.00, in the form of exchanges/2-record-a-payment.txt.";
        }
        return null;
    }

    static String response(String message) {
        String first = firstLine(message);
        Matcher m = Pattern.compile("HTTP/\\S+\\s+(\\d{3})\\b\\s*(.*)").matcher(first);
        if (!m.matches()) {
            return "its first line should be HTTP/1.1, a status code and the code's name. It is: " + first;
        }
        String code = m.group(1);
        if (!code.equals("404")) {
            return switch (code) {
                case "400" -> "the code is 400, but this request can be read: its form is right. What is wrong?";
                case "409" -> "the code is 409. Ask first: does the thing the path names exist?";
                default -> code.startsWith("2") ? "the code is " + code + ", which says that it went well."
                        : code.startsWith("5") ? "the code is " + code + ", which says that the server is at fault. Is it?"
                        : "the code is " + code + ". Choose from the six in the README.";
            };
        }
        if (!m.group(2).strip().equalsIgnoreCase(NAMES.get(code))) {
            return "write the code's name after " + code + ". The README's list and today's slides have it.";
        }
        String problem = json(message);
        if (problem != null) {
            return problem;
        }
        String body = body(message);
        if (!body.matches("(?s)\\{.*\"[^\"]+\"\\s*:\\s*\"[^\"]+\".*}")) {
            return "the body should be JSON that says what is wrong, in the form of the 400 response in "
                    + "exchanges/3-an-amount-in-words.txt.";
        }
        return body.contains("two decimal places") ? "the body still gives the reason of the 400 example." : null;
    }

    /** What is wrong with the blank line, the Content-Type or the body, or null. */
    static String json(String message) {
        String type = header(message, "Content-Type");
        if (type == null) {
            return "no header says that the body is JSON.";
        }
        if (!type.toLowerCase(Locale.ROOT).startsWith("application/json")) {
            return "Content-Type is " + type + ". For JSON it is application/json.";
        }
        return body(message).isBlank() ? "there is no body after a blank line." : null;
    }

    static String firstLine(String message) {
        return message.stripLeading().split("\n", 2)[0].strip();
    }

    static String head(String message) {
        return message.stripLeading().split("\n[ \\t]*\n", 2)[0];
    }

    static String body(String message) {
        String[] parts = message.stripLeading().split("\n[ \\t]*\n", 2);
        return parts.length < 2 ? "" : parts[1].strip();
    }

    static String header(String message, String name) {
        Matcher m = Pattern.compile("(?im)^\\s*" + name + "\\s*:\\s*(\\S.*)$").matcher(head(message));
        return m.find() ? m.group(1).strip() : null;
    }

    static String layer(String s) {
        if (s == null) {
            return gone("Step 4. Who refuses it");
        }
        String layer = value(s, "Layer");
        String decided = value(s, "Decided on line");
        String written = value(s, "Status code written on line");
        String because = value(s, "Because");
        if (layer == null || decided == null || written == null || because == null) {
            return "the label \"" + (layer == null ? "Layer:" : decided == null ? "Decided on line:"
                    : written == null ? "Status code written on line:" : "Because:") + "\" is gone. Put it back.";
        }
        if (layer.isEmpty()) {
            return "no layer is named yet.";
        }
        String name = clean(layer).replaceFirst("^the ", "").replaceFirst(" layer$", "");
        if (!List.of("controller", "service", "repository").contains(name)) {
            return "\"" + layer + "\" is not one of the three layers. Write one: controller, service or repository.";
        }
        if (name.equals("controller")) {
            return "the controller checks the request's form, and this request's form is right. Who decides after that?";
        }
        if (name.equals("repository")) {
            return "the repository fetches rows and reports what it found. Who decides what finding nothing means?";
        }
        String first = number(decided);
        String second = number(written);
        if (first.isEmpty() || second.isEmpty()) {
            return "write one line number of your step 2 list after \"" + (first.isEmpty() ? "Decided on line:"
                    : "Status code written on line:") + "\".";
        }
        if (!first.equals("7")) {
            return "line " + first + " of the list is not where it decides. What must have come back before it can?";
        }
        if (!second.equals("8")) {
            return "line " + second + " of the list is not where the status code is written. Which layer knows HTTP?";
        }
        return words(because) < 5 ? "write a sentence of five words or more after Because: that says what this layer knows." : null;
    }

    static String number(String text) {
        Matcher m = Pattern.compile("\\D*(\\d+)\\D*").matcher(text);
        return m.matches() ? m.group(1) : "";
    }

    static String places(String s) {
        if (s == null) {
            return gone("Step 5. Where each thing is kept");
        }
        String[][] things = {{"The case", "the database"}, {"Who is asking", "the request"},
                {"A half-typed amount", "the browser"}};
        String[] hints = {"It must outlive every restart.",
                "HTTP is stateless: where does the server find it, each time?",
                "Nothing has been sent yet. Who knows about it?"};
        for (int i = 0; i < things.length; i++) {
            String value = value(s, things[i][0]);
            if (value == null) {
                return "the label \"" + things[i][0] + ":\" is gone. Put it back.";
            }
            if (value.isEmpty()) {
                return "\"" + things[i][0] + ":\" has no place yet.";
            }
            String[] parts = value.split("(?i),?\\s+because\\b", 2);
            String place = clean(parts[0]);
            if (!place.startsWith("the ")) {
                place = "the " + place;
            }
            if (!List.of("the database", "the request", "the browser", "the application server's memory").contains(place)) {
                return "\"" + things[i][0] + ":\" starts with \"" + parts[0].strip() + "\". Start with one place from the "
                        + "README's list, then a comma and because.";
            }
            if (!place.equals(things[i][1])) {
                return "\"" + things[i][0] + ":\" is not kept in " + place + ". " + hints[i];
            }
            if (parts.length < 2 || words(parts[1]) < 1) {
                return "\"" + things[i][0] + ":\" has a place and no reason. Write because, then why.";
            }
        }
        return null;
    }

    static String tradeOff(String s) {
        if (s == null) {
            return gone("Step 6. Payments as a service of their own");
        }
        for (String label : List.of("Gain", "Cost")) {
            String value = value(s, label);
            if (value == null) {
                return "the label \"" + label + ":\" is gone. Put it back.";
            }
            if (words(value) < 5) {
                return "write one sentence of five words or more after " + label + ":.";
            }
            if (!value.toLowerCase(Locale.ROOT).contains("payment")) {
                return "the sentence after " + label + ": does not use the word \"payment\". Say it about this desk.";
            }
        }
        if (clean(value(s, "Gain")).equals(clean(value(s, "Cost")))) {
            return "the gain and the cost are the same sentence.";
        }
        return null;
    }

    static String early(String s) {
        String code = s == null ? null : value(s, "Status code");
        if (code == null || code.isEmpty()) {
            return "The \"Finished early?\" part is not started. It is optional.";
        }
        Matcher m = Pattern.compile("\\d{3}").matcher(code);
        if (!m.find()) {
            return "Finished early: write a three-digit code after \"Status code:\".";
        }
        if (!m.group().equals("500") && !m.group().equals("503")) {
            return "Finished early: " + m.group() + " is not it. The request is fine, and the server cannot answer it. "
                    + "Which class says that?";
        }
        String because = value(s, "Because");
        return because == null || words(because) < 5 ? "Finished early: the code fits. Add your reason after \"Because:\"."
                : "Finished early: " + m.group() + " fits, and your reason is there for the recap.";
    }

    /** The text after a label, with the lines under it up to the next label, or null when the label is gone. */
    static String value(String section, String label) {
        Matcher m = Pattern.compile("(?ims)^[\\s*-]*" + Pattern.quote(label) + "\\s*:\\**(.*?)(?=^[\\s*-]*(?:Layer|Decided on line|Status code written on line|Because|"
                + "The case|Who is asking|A half-typed amount|Gain|Cost|Status code)\\s*:|\\z)").matcher(section);
        return m.find() ? m.group(1).strip().replaceAll("\\s+", " ") : null;
    }

    static String clean(String text) {
        return text.toLowerCase(Locale.ROOT).replace('’', '\'').replaceAll("[*`_.,]", "").strip().replaceAll("\\s+", " ");
    }

    static int words(String text) {
        Matcher m = Pattern.compile("[\\p{L}\\d][\\p{L}\\d'’.,/-]*").matcher(text);
        int count = 0;
        while (m.find()) {
            count++;
        }
        return count;
    }
}
