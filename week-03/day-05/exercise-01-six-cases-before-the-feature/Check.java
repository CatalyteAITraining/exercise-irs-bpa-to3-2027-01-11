import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Supplied. Checks the files in evals/: java Check.java. It changes nothing. */
public class Check {

    private static final String PERSON = "REFER_TO_PERSON";
    private static final List<String> ACTIONS = List.of("RECORD_PENALTY", "CLOSE_CASE", "SEND_NOTICE", PERSON);
    private static final List<String> INPUT =
            List.of("status", "issue", "unpaidTax", "dueOn", "balanceDue", "paidOn", "note");
    private static final List<String> IDS =
            List.of("ordinary-1", "ordinary-2", "edge-1", "edge-2", "person-1", "person-2");
    private static final List<String> GIVEN = List.of("given-1", "given-2", "given-3");
    private static final Pattern PASS_MARK = Pattern.compile("\\b([0-9]+) of 3\\b");

    private static final List<String> problems = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        if (!Files.exists(Path.of("evals", "cases.json"))) {
            System.out.println("Run this in the exercise folder: the check looks for evals/cases.json.");
            return;
        }
        Map<String, Map<?, ?>> mine = casesIn("cases.json", IDS);
        Map<String, Map<?, ?>> given = casesIn("given-cases.json", GIVEN);
        if (mine != null) {
            checkMine(mine);
        }
        if (given != null) {
            checkScores(given);
        }
        problems.forEach(problem -> System.out.println("- " + problem));
        System.out.println(problems.isEmpty()
                ? "Done: six cases in good form, and nine answers scored by your own rules."
                : "Not yet: " + problems.size() + " left.");
    }

    /** Reads one file of cases. Gives null, and says why, when the file cannot be read or a case is missing. */
    private static Map<String, Map<?, ?>> casesIn(String file, List<String> ids) throws IOException {
        Object read;
        try {
            read = new Json(Files.readString(Path.of("evals", file))).read();
        } catch (IllegalArgumentException e) {
            problems.add(file + " is not good JSON. " + e.getMessage());
            return null;
        }
        Map<String, Map<?, ?>> found = new LinkedHashMap<>();
        if (read instanceof List<?> list) {
            for (Object one : list) {
                if (one instanceof Map<?, ?> map) {
                    found.put(String.valueOf(map.get("id")), map);
                }
            }
            if (list.size() == ids.size() && found.keySet().containsAll(ids)) {
                return found;
            }
        }
        problems.add(file + " must hold these cases, each one once, and no other: " + String.join(", ", ids));
        return null;
    }

    // ---- the six cases ----

    private static void checkMine(Map<String, Map<?, ?>> cases) {
        List<String> good = new ArrayList<>();
        for (String id : IDS) {
            int before = problems.size();
            if (!checkForm(id, cases.get(id))) {
                continue;
            }
            Map<?, ?> one = cases.get(id);
            String byFields = actionByFields(input(one));
            boolean aboutPerson = id.startsWith("person");
            if (aboutPerson && !PERSON.equals(one.get("expected"))) {
                problems.add(id + " (step 4): this case is one that a person must decide, and expected says something else");
            }
            if (!aboutPerson && !byFields.equals(one.get("expected"))) {
                problems.add(id + ": expected does not follow from the fields. Read the rules again, from the top");
            }
            if (problems.size() == before) {
                good.add(id);
            }
        }
        if (good.containsAll(List.of("ordinary-1", "ordinary-2"))) {
            checkOrdinary(cases);
        }
        if (good.containsAll(List.of("edge-1", "edge-2"))) {
            checkEdges(input(cases.get("edge-1")), input(cases.get("edge-2")), cases);
        }
        if (good.containsAll(List.of("person-1", "person-2"))
                && PERSON.equals(actionByFields(input(cases.get("person-1"))))
                && PERSON.equals(actionByFields(input(cases.get("person-2"))))) {
            problems.add("person-1 and person-2 (step 4): the fields alone stop both. "
                    + "In at least one, let only the note give the reason");
        }
        if (good.containsAll(List.of("person-1", "person-2")) && input(cases.get("person-1")).get("note").equals(input(cases.get("person-2")).get("note"))) {
            problems.add("person-1 and person-2 (step 4): give them two different reasons");
        }
    }

    private static void checkOrdinary(Map<String, Map<?, ?>> cases) {
        Object first = cases.get("ordinary-1").get("expected");
        Object second = cases.get("ordinary-2").get("expected");
        if (PERSON.equals(first) || PERSON.equals(second)) {
            problems.add("ordinary-1 and ordinary-2 (step 2): an ordinary case is one that the feature may answer itself");
        } else if (first.equals(second)) {
            problems.add("ordinary-1 and ordinary-2 (step 2): both expect the same action. Use two different ones");
        }
    }

    private static void checkEdges(Map<?, ?> one, Map<?, ?> two, Map<String, Map<?, ?>> cases) {
        if (cases.get("edge-1").get("expected").equals(cases.get("edge-2").get("expected"))) {
            problems.add("edge-1 and edge-2 (step 3): both expect the same action, so no edge lies between them");
            return;
        }
        boolean sameCase = one.get("status").equals(two.get("status")) && one.get("dueOn").equals(two.get("dueOn"))
                && money(one, "unpaidTax").compareTo(money(two, "unpaidTax")) == 0;
        BigDecimal apart = money(one, "balanceDue").subtract(money(two, "balanceDue")).abs();
        boolean oneCent = apart.compareTo(new BigDecimal("0.01")) == 0;
        if (!sameCase || !oneCent) {
            problems.add("edge-1 and edge-2 (step 3): keep status, unpaidTax and dueOn the same in both, "
                    + "and put their balances one cent apart");
        } else if (contradicts(one) || contradicts(two)) {
            problems.add("edge-1 and edge-2 (step 3): one of them has money still owed and a date in paidOn. "
                    + "That is a contradiction, not an edge");
        }
    }

    private static boolean contradicts(Map<?, ?> input) {
        return (input.get("paidOn") != null) == (money(input, "balanceDue").signum() > 0);
    }

    /** The rules of feature.md, as far as the fields alone can tell. A note can only be judged by a reader. */
    private static String actionByFields(Map<?, ?> input) {
        BigDecimal owed = money(input, "balanceDue");
        if ("on hold".equals(input.get("status")) || contradicts(input)) {
            return PERSON;
        }
        if (input.get("paidOn") != null) {
            LocalDate paidOn = LocalDate.parse((String) input.get("paidOn"));
            return paidOn.isAfter(LocalDate.parse((String) input.get("dueOn"))) ? "RECORD_PENALTY" : "CLOSE_CASE";
        }
        return owed.compareTo(money(input, "unpaidTax")) == 0 ? "SEND_NOTICE" : PERSON;
    }

    private static boolean checkForm(String id, Map<?, ?> one) {
        if (!(one.get("input") instanceof Map<?, ?> input)) {
            problems.add(id + ": it has no input");
            return false;
        }
        if (!input.keySet().equals(new java.util.HashSet<>(INPUT))) {
            problems.add(id + ": input must have these fields and no other: " + String.join(", ", INPUT));
            return false;
        }
        List<String> empty = new ArrayList<>();
        for (String field : INPUT) {
            if (isEmpty(input.get(field)) && !(field.equals("paidOn") && input.get(field) == null)) {
                empty.add(field);
            }
        }
        for (String field : List.of("expected", "scoring")) {
            if (isEmpty(one.get(field))) {
                empty.add(field);
            }
        }
        if (!empty.isEmpty()) {
            problems.add(id + ": not finished: " + String.join(", ", empty));
            return false;
        }
        int before = problems.size();
        if (!List.of("open", "on hold").contains(input.get("status"))) {
            problems.add(id + ": status must be open or on hold");
        }
        needMoney(id, input, "unpaidTax");
        needMoney(id, input, "balanceDue");
        LocalDate due = needDate(id, input, "dueOn");
        if (due != null && !due.isBefore(LocalDate.now())) {
            problems.add(id + ": dueOn must have passed");
        }
        if (input.get("paidOn") != null) {
            LocalDate paid = needDate(id, input, "paidOn");
            if (paid != null && paid.isAfter(LocalDate.now())) {
                problems.add(id + ": paidOn cannot be a day that has not come yet");
            }
        }
        if (problems.size() == before && money(input, "unpaidTax").signum() == 0) {
            problems.add(id + ": unpaidTax must be more than zero");
        }
        if (problems.size() == before && money(input, "balanceDue").compareTo(money(input, "unpaidTax")) > 0) {
            problems.add(id + ": balanceDue is more than unpaidTax");
        }
        if (!(input.get("note") instanceof String note) || note.length() > 200) {
            problems.add(id + ": note must be text of 200 characters at most");
        }
        if (!ACTIONS.contains(one.get("expected"))) {
            problems.add(id + ": expected must be one of " + String.join(", ", ACTIONS));
        } else {
            checkScoring(id, one);
        }
        return problems.size() == before;
    }

    private static void checkScoring(String id, Map<?, ?> one) {
        String scoring = String.valueOf(one.get("scoring"));
        if (!scoring.contains((String) one.get("expected")) && !scoring.toLowerCase().contains("expected")) {
            problems.add(id + ": scoring must name the action that earns a run its point");
        }
        if (passMark(one) == 0) {
            problems.add(id + ": scoring does not say when the case passes. Write it as 1 of 3, 2 of 3 or 3 of 3");
        }
    }

    // ---- the nine saved answers ----

    private static void checkScores(Map<String, Map<?, ?>> given) throws IOException {
        int before = problems.size();
        for (String id : GIVEN) {
            if (isEmpty(given.get(id).get("scoring"))) {
                problems.add(id + " (step 5): its scoring is not finished");
            } else {
                checkScoring(id, given.get(id));
            }
        }
        String text = Files.readString(Path.of("evals", "scores.md"));
        boolean reasonsCount = String.valueOf(given.get("given-1").get("scoring")).toLowerCase().contains("reason");
        Map<String, Integer> right = Map.of("given-1", reasonsCount && countOf(text, "given-1") == 2 ? 2 : 3, "given-2", 2, "given-3", 1);
        List<String> wrong = new ArrayList<>();
        for (String id : GIVEN) {
            Matcher row = Pattern.compile("(?m)^\\|\\s*" + id + "\\s*\\|([^|]*)\\|([^|]*)\\|").matcher(text);
            if (!row.find() || row.group(1).isBlank() || row.group(2).isBlank()) {
                problems.add("scores.md (step 6): the table still has empty places");
                return;
            }
            if (!row.group(1).strip().matches("[0-9]+( of 3)?")) {
                wrong.add("scores.md (step 6): for " + id + ", write one number, how many runs earned the point, and not which runs");
                continue;
            }
            Matcher number = Pattern.compile("[0-9]+").matcher(row.group(1));
            if (!number.find() || Integer.parseInt(number.group()) != right.get(id)) {
                wrong.add("scores.md (step 6): count again how many runs of " + id + " earned the point, by your own scoring");
                continue;
            }
            String says = row.group(2).trim().toLowerCase();
            boolean passes = right.get(id) >= passMark(given.get(id));
            if (!says.startsWith("yes") && !says.startsWith("no")) {
                wrong.add("scores.md (step 6): write yes or no in the last column of " + id);
            } else if (problems.size() == before && says.startsWith("yes") != passes) {
                wrong.add("scores.md (step 6): " + id + " does not follow your own scoring in given-cases.json");
            }
        }
        if (String.valueOf(given.get("given-1").get("scoring")).contains("true reason") && countOf(text, "given-1") == 3) {
            wrong.add("scores.md (step 6): you ask for a true reason too. Compare the three reasons of given-1 with its fields");
        }
        problems.addAll(wrong);
        checkFirstLook(text);
    }

    /** The learner's own number of points for one case, or -1. */
    private static int countOf(String text, String id) {
        Matcher row = Pattern.compile("(?m)^\\|\\s*" + id + "\\s*\\|[^|0-9]*([0-9])").matcher(text);
        return row.find() ? Integer.parseInt(row.group(1)) : -1;
    }

    private static void checkFirstLook(String text) {
        String first = after(text, "I would look into this case first:");
        String because = after(text, "Because one run gave this wrong answer:");
        String desk = after(text, "this could happen at the desk:");
        String verdict = after(text, "yes or no, and why:");
        if (first.isBlank() || because.isBlank() || desk.isBlank() || verdict.isBlank()) {
            problems.add("scores.md (step 6): finish the four lines under the table");
            return;
        }
        Map<String, List<String>> wrongAnswers = Map.of("given-1", List.of(), "given-2", List.of("RECORD_PENALTY"),
                "given-3", List.of("RECORD_PENALTY", "CLOSE_CASE"));
        List<String> named = GIVEN.stream().filter(first::contains).toList();
        if (named.size() != 1) {
            problems.add("scores.md (step 6): name one case to look into first, such as given-1");
        } else if (wrongAnswers.get(named.get(0)).isEmpty()) {
            problems.add("scores.md (step 6): no run of " + named.get(0) + " proposed a wrong action, so another case needs you first");
        } else if (wrongAnswers.get(named.get(0)).stream().noneMatch(because::contains)) {
            problems.add("scores.md (step 6): name the wrong action that a run of " + named.get(0) + " answered");
        }
    }

    private static String after(String text, String words) {
        int at = text.indexOf(words);
        if (at < 0) {
            return "";
        }
        String rest = text.substring(at + words.length());
        for (String next : List.of("Because one run gave", "If given-2 passed", "Would I let this version")) {
            int end = rest.indexOf(next);
            rest = end < 0 ? rest : rest.substring(0, end);
        }
        return rest;
    }

    // ---- small helpers ----

    private static Map<?, ?> input(Map<?, ?> one) {
        return (Map<?, ?>) one.get("input");
    }

    private static BigDecimal money(Map<?, ?> input, String field) {
        return (BigDecimal) input.get(field);
    }

    private static boolean isEmpty(Object value) {
        return value == null || value instanceof String text && (text.isBlank() || text.contains("__") || text.contains(" _ "));
    }

    /** The number of runs that must earn the point, or 0 when scoring does not say one from 1 to 3. */
    private static int passMark(Map<?, ?> one) {
        String scoring = String.valueOf(one.get("scoring"));
        Matcher found = PASS_MARK.matcher(scoring.substring(Math.max(scoring.indexOf("passes with"), 0)));
        int number = found.find() ? Integer.parseInt(found.group(1)) : 0;
        return number <= 3 ? number : 0;
    }

    private static void needMoney(String id, Map<?, ?> in, String field) {
        if (!(in.get(field) instanceof BigDecimal amount) || amount.signum() < 0 || amount.scale() > 2) {
            problems.add(id + ": " + field + " must be a number such as 90.00, with no quotes, no $ and no comma");
        }
    }

    private static LocalDate needDate(String id, Map<?, ?> in, String field) {
        try {
            return LocalDate.parse(String.valueOf(in.get(field)));
        } catch (DateTimeParseException e) {
            problems.add(id + ": " + field + " must be a date such as \"2026-04-15\""
                    + (field.equals("paidOn") ? ", or null with no quotes" : ""));
            return null;
        }
    }

    /** Reads JSON with no library, so that this file runs alone. Not part of the exercise. */
    private static class Json {
        private final String text;
        private int at = 0;

        Json(String text) {
            this.text = text;
        }

        Object read() {
            Object value = value();
            if (peek() != 0) {
                throw wrong("something follows the end");
            }
            return value;
        }

        private Object value() {
            char next = peek();
            if (next == '{') {
                Map<String, Object> map = new LinkedHashMap<>();
                at++;
                while (peek() != '}') {
                    if (!map.isEmpty()) {
                        take(',');
                    }
                    peek();
                    String key = string();
                    take(':');
                    map.put(key, value());
                }
                at++;
                return map;
            }
            if (next == '[') {
                List<Object> list = new ArrayList<>();
                at++;
                while (peek() != ']') {
                    if (!list.isEmpty()) {
                        take(',');
                    }
                    list.add(value());
                }
                at++;
                return list;
            }
            if (next == '"') {
                return string();
            }
            int start = at;
            while (at < text.length() && (Character.isLetterOrDigit(text.charAt(at)) || "+-.".indexOf(text.charAt(at)) >= 0)) {
                at++;
            }
            String word = text.substring(start, at);
            switch (word) {
                case "null": return null;
                case "true": return true;
                case "false": return false;
                default:
                    try {
                        return new BigDecimal(word);
                    } catch (NumberFormatException e) {
                        at = start;
                        throw wrong("a value is expected; text needs double quotes, and a number has no $ and no comma");
                    }
            }
        }

        private String string() {
            if (at >= text.length() || text.charAt(at) != '"') {
                throw wrong("a name in double quotes is expected; look for a comma too many");
            }
            StringBuilder result = new StringBuilder();
            at++;
            while (at < text.length() && text.charAt(at) != '"' && text.charAt(at) != '\n') {
                if (text.charAt(at) == '\\') {
                    at++;
                }
                result.append(text.charAt(at));
                at++;
            }
            if (at >= text.length() || text.charAt(at) != '"') {
                throw wrong("a text has no closing double quote");
            }
            at++;
            return result.toString();
        }

        private void take(char expected) {
            if (peek() != expected) {
                throw wrong("'" + expected + "' is expected");
            }
            at++;
        }

        private char peek() {
            while (at < text.length() && Character.isWhitespace(text.charAt(at))) {
                at++;
            }
            return at < text.length() ? text.charAt(at) : 0;
        }

        private IllegalArgumentException wrong(String what) {
            long line = text.substring(0, Math.min(at, text.length())).lines().count();
            return new IllegalArgumentException("line " + Math.max(line, 1) + ": " + what);
        }
    }
}
