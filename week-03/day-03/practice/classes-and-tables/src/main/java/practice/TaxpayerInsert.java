package practice;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Adds a taxpayer with SQL we write ourselves, and reads back the key that the database made. */
@Repository
public class TaxpayerInsert {

    private final JdbcClient jdbc;

    public TaxpayerInsert(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public int add(String ref, String name, String city) {
        return jdbc.sql("""
                INSERT INTO taxpayer (taxpayer_ref, full_name, city)
                VALUES (:ref, :name, :city)
                RETURNING taxpayer_id
                """)
                .param("ref", ref)
                .param("name", name)
                .param("city", city)
                .query(Integer.class)
                .single();
    }
}
