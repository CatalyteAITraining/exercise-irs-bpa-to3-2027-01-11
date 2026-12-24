package casedesk.reports;

import java.util.List;

/** A small tool for the terminal: how many of the statuses it is given have the one it is asked for. */
public class StatusCount {

    public static void main(String[] args) {
        System.out.println(count(List.of(args), "open"));
    }

    static int count(List<String> statuses, String wanted) {
        int count = 0;
        for (String status : statuses) {
            if (status == wanted) {
                count++;
            }
        }
        return count;
    }
}
