import java.util.List;

public class Handout {
    public static void main(String[] args) {
        List<TaxReturn> returns = Sample.returns();
        Inbox inbox = new Inbox();
        inbox.receive(returns.get(0));

        List<TaxReturn> snap = inbox.getSnapshot();
        List<TaxReturn> view = inbox.getView();
        inbox.receive(returns.get(1));

        System.out.println("Snapshot: " + snap.size());
        System.out.println("View: " + view.size());
        // view.add(returns.get(2));
        System.out.println("Inbox: " + inbox.getView().size());
    }
}
