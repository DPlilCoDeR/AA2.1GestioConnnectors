package dao.impl;

import dao.DataSourceSingleton;
import dao.ProducteDAO;
import exception.ProducteException;
import model.Producte;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProducteDAOImplTest {

    private static DataSource dataSource;
    private ProducteDAO dao;

    @BeforeAll
    static void beforeAll() {
        dataSource = DataSourceSingleton.getDataSource();
    }

    @BeforeEach
    void beforeEach() throws SQLException {
        dao = new ProducteDAOImpl(dataSource);

        try (Connection conn = dataSource.getConnection();
             Statement st = conn.createStatement();) {
            st.execute("DELETE FROM comanda_producte;");
            st.execute("DELETE FROM producte;");
            st.execute("DELETE FROM comanda;");
            st.execute("DELETE FROM client;");

        }
    }

    @Test
    void createTest() {
        Producte pTest = new Producte("tornillo", 1, 5);

        dao.create(pTest);

        List<Producte> todos = dao.findAll();

        assertEquals(1, todos.size());
        assertEquals("tornillo", todos.get(0).getNom());
        assertEquals(1, todos.get(0).getPreu());
        assertEquals(5, todos.get(0).getStock());
    }


    @Test
    void findTestException() {
        Producte pTest = new Producte("tornillo", 1, 5);
        int id = 9999;

        dao.create(pTest);

        assertThrows(ProducteException.class, () -> dao.find(id));
    }

    @Test
    void findAllTest() {
        Producte pTest = new Producte("tornillo", 1, 5);
        Producte pTest2 = new Producte("tuerca", 1.2, 10);
        dao.create(pTest);
        dao.create(pTest2);

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void updateTest() {

        Producte pTest = new Producte("tornillo", 1, 5);
        dao.create(pTest);
        int id = pTest.getId();

        Producte pTest2 = new Producte(id,"tornillo", 1.3, 10);

        dao.update(pTest2);

        Producte pUpdated = dao.find(id);

        assertTrue(id > 0);
        assertEquals(id, pUpdated.getId());
        assertEquals(pTest.getNom(), pUpdated.getNom());
        assertEquals(1.3, pUpdated.getPreu());
        assertEquals(10, pUpdated.getStock());
    }

    @Test
    void updateTestException() {
        assertThrows(ProducteException.class, () -> dao.update(new Producte(9999,"tornillo", 1, 5)));
    }

    @Test
    void deleteTest() {
        Producte pTest = new Producte("tornillo", 1, 5);
        dao.create(pTest);

        int id = dao.findAll().get(0).getId();

        dao.delete(id);
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void deleteTestException() {
        assertThrows(ProducteException.class, () -> dao.delete(9999));
    }
}
