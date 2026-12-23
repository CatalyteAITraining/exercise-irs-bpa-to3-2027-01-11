package practice;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Runs one demo and stops. The first word after "run" names it: see the README. */
@SpringBootApplication
public class Demos {

    public static void main(String[] args) {
        SpringApplication.run(Demos.class, args);
    }

    @Bean
    CommandLineRunner runOne(Steps steps, TaxpayerStore store, IssueReport report, TaxpayerInsert insert,
            NewWorkerService newWorkers) {
        return args -> {
            String demo = args.length == 0 ? "" : args[0];
            switch (demo) {
                case "save-new" -> steps.saveNew();
                case "store" -> say(store.find("TP-0104").toString());
                case "same-key" -> steps.sameKey();
                case "lazy" -> steps.lazy();
                case "list" -> steps.list();
                case "list-joined" -> steps.listJoined();
                case "count" -> report.casesByIssue("open").forEach(row -> say(row.toString()));
                case "returning" -> say("The new taxpayer has number "
                        + insert.add("TP-0150", "Gail Stone", "Akron"));
                case "without" -> addOnClosedCase(() ->
                        newWorkers.addWithoutTransaction("W21", "Jo Park", 1052));
                case "with" -> addOnClosedCase(() ->
                        newWorkers.addInTransaction("W22", "Max Reed", 1052));
                default -> say("Name a demo: save-new, lazy, store, same-key, list, list-joined, count, "
                        + "returning, without or with.");
            }
        };
    }

    private static void addOnClosedCase(Runnable add) {
        try {
            add.run();
        } catch (IllegalStateException e) {
            say("The method threw: " + e.getMessage());
        }
    }

    static void say(String text) {
        System.out.println(">> " + text);
    }

    /** The demos that read objects. @Transactional keeps one context open in each; the afternoon explains it. */
    @Component
    static class Steps {

        private final CaseWorkerRepository workers;
        private final TaxpayerRepository taxpayers;
        private final FiledReturnRepository returns;

        Steps(CaseWorkerRepository workers, TaxpayerRepository taxpayers, FiledReturnRepository returns) {
            this.workers = workers;
            this.taxpayers = taxpayers;
            this.returns = returns;
        }

        @Transactional
        public void saveNew() {
            Taxpayer saved = taxpayers.save(new Taxpayer("TP-0145", "Evan Ruiz", "Akron"));
            say("The database gave the new taxpayer number " + saved.getTaxpayerId());
        }

        public void sameKey() {
            workers.save(new CaseWorker("W12", "Ada Brand", "Akron"));
            say("Saved W12, Ada Brand, Akron. No error.");
        }

        @Transactional
        public void lazy() {
            FiledReturn filed = returns.findByReturnNo("R-1003").orElseThrow();
            say("Read return " + filed.getReturnNo() + ". Next: its taxpayer's name.");
            say("Filed by " + filed.getTaxpayer().getFullName());
        }

        @Transactional
        public void list() {
            print(returns.findAll());
        }

        @Transactional
        public void listJoined() {
            print(returns.findAllWithTaxpayer());
        }

        private static void print(List<FiledReturn> all) {
            for (FiledReturn filed : all) {
                say(filed.getReturnNo() + " " + filed.getTaxpayer().getFullName());
            }
        }
    }
}
