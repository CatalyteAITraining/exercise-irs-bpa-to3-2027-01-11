package workerdesk;

import org.springframework.stereotype.Component;

/** Nothing in this project calls new DeskSign(). The constructor prints a line when somebody does. */
@Component
public class DeskSign {

    public DeskSign() {
        System.out.println("DeskSign: somebody made me.");
    }
}
