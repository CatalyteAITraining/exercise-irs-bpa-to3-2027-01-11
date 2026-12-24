package supplies;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Keeps the orders in PostgreSQL. */
@Repository
public class OrderStore {

    private final JdbcClient jdbc;

    public OrderStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<SupplyOrder> find(int orderId) {
        return jdbc.sql("SELECT order_id, item, amount, ordered_by, status FROM supply_order WHERE order_id = :orderId")
                .param("orderId", orderId)
                .query(SupplyOrder.class).optional();
    }

    /** The orders of this person for this item. */
    public List<SupplyOrder> search(String person, String item) {
        String sql = "SELECT order_id, item, amount, ordered_by, status FROM supply_order"
                + " WHERE ordered_by = :person AND item = '" + item + "'"
                + " ORDER BY order_id";
        return jdbc.sql(sql)
                .param("person", person)
                .query(SupplyOrder.class).list();
    }

    public void sign(int orderId) {
        jdbc.sql("UPDATE supply_order SET status = 'signed' WHERE order_id = :orderId")
                .param("orderId", orderId)
                .update();
    }
}
