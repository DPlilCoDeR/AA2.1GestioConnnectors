package services;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dao.DataSourceSingleton;
import dao.ProducteDAO;
import dao.impl.ProducteDAOImpl;
import exception.ProducteException;
import model.Producte;
import service.ProducteService;

public class ProducteServiceTest {

    private ProducteService service;
    private ProducteDAO dao;
    private static DataSource dataSource;

    @BeforeAll
    public static void setUpBeforeAll() {
        dataSource = DataSourceSingleton.getDataSource();
    }

    @BeforeEach
    void setUp() throws SQLException {
        dao = new ProducteDAOImpl(dataSource);
        service = new ProducteService(dao);

        try (Connection con = dataSource.getConnection();
                Statement st = con.createStatement()) {
            st.execute("DELETE FROM comanda_producte");
            st.execute("DELETE FROM client");
            st.execute("DELETE FROM comanda");
            st.execute("DELETE FROM producte");
        }
    }

    /**
     * Happy path
     * test for adding a new product. It checks that the product is added
     * successfully and has a non-null ID.
     */
    @Test
    void testAfegirNou() {
        Producte producte = new Producte("Producte Test", 10, 100);
        service.afegirNou(producte);

        assertTrue(producte.getId() > 0);
    }

    /**
     * Test for adding a new product with a null name. It checks that a
     * ProducteException is thrown.
     */
    @Test
    void testAfegirNouNomBuit() {
        Producte producte = new Producte("", 10, 100);
        assertThrows(ProducteException.class, () -> service.afegirNou(producte));
    }

    /**
     * Test for adding a new product with a negative price. It checks that a
     * ProducteException is thrown.
     */
    @Test
    void testAfegirNouPreuNegatiu() {
        Producte producte = new Producte("Producte Test", -10, 100);
        assertThrows(ProducteException.class, () -> service.afegirNou(producte));
    }

    /**
     * Test for adding a new product with a negative stock. It checks that a
     * ProducteException is thrown.
     */
    @Test
    void testAfegirNouStockNegatiu() {
        Producte producte = new Producte("Producte Test", 10, -100);
        assertThrows(ProducteException.class, () -> service.afegirNou(producte));
    }

    /**
     * Test for adding a new product with a null name. It checks that a
     * ProducteException is thrown.
     */
    @Test
    void testAfegirNouNomNull() {
        Producte producte = new Producte(null, 10, 100);
        assertThrows(ProducteException.class, () -> service.afegirNou(producte));
    }

    /**
     * Happy path
     * Test for searching a product by ID. It checks that the product is found
     * correctly.
     */
    @Test
    void testCercaPerId() {
        Producte producte = new Producte("Producte Test", 10, 100);
        service.afegirNou(producte);

        Producte foundProducte = service.cercaPerId(producte.getId());
        assertEquals(producte.getId(), foundProducte.getId());
    }

    /**
     * Test for searching a product by ID. checks that throws the exception if id is
     * negative.
     */
    @Test
    void testCercaPerIdNegatiu() {
        int id = -1;

        assertThrows(ProducteException.class, () -> service.cercaPerId(id));
    }

    /**
     * Test for searching a product by ID 0. It checks that a
     * ProducteException is thrown.
     */
    @Test
    void testCercaPerIdZero() {
        int id = 0;

        assertThrows(ProducteException.class, () -> service.cercaPerId(id));
    }

    /**
     * Happy path
     * test for searching a product by name. It checks that the product
     * is found correctly.
     */
    @Test
    void testCercaPerNom() {
        Producte producte = new Producte("test", 10, 100);
        service.afegirNou(producte);

        assertEquals(producte, service.cercaPerNom(producte.getNom()));
        assertEquals(producte.getId(), service.cercaPerNom(producte.getNom()).getId());
    }

    /**
     * Test for searching a product by a null name. It checks that a
     * ProducteException is thrown.
     */
    @Test
    void testCercaPerNomNull() {
        assertThrows(ProducteException.class, () -> service.cercaPerNom(null));
    }

    /**
     * Test for searching a product by an empty name. It checks that a
     * ProducteException is thrown.
     */
    @Test
    void testCercaPerNomBuit() {
        assertThrows(ProducteException.class, () -> service.cercaPerNom(" "));
    }

    /**
     * Happy path
     * test for incrementing a product's stock. It checks that the stock
     * is increased correctly.
     */
    @Test
    void testIncrementarStock() {
        Producte producte = new Producte("lapiz", 2.2, 10);
        service.afegirNou(producte);

        service.incrementarStock(producte.getId(), 5);

        assertEquals(15, service.cercaPerId(producte.getId()).getStock());
    }

    /**
     * Test for incrementing the stock with an invalid ID (0). It checks
     * that a ProducteException is thrown.
     */
    @Test
    void testIncrementarStockIdNoValid() {
        assertThrows(ProducteException.class, () -> service.incrementarStock(0, 5));
    }

    /**
     * Test for incrementing the stock with a negative quantity. It
     * checks that a ProducteException is thrown.
     */
    @Test
    void testIncrementarStockNegatiu() {
        assertThrows(ProducteException.class, () -> service.incrementarStock(1, -3));
    }

    /**
     * Happy path
     * test for listing all products. It checks that the returned list
     * has the expected size.
     */
    @Test
    void testLlistarTots() {
        service.afegirNou(new Producte("lapiz", 2.2, 10));
        service.afegirNou(new Producte("boli", 3.0, 5));

        assertEquals(2, service.llistarTots().size());
    }

    /**
     * Happy path
     * test for modifying a product. It checks that the modified field is
     * updated correctly.
     */
    @Test
    void testModificar() {
        Producte producte = new Producte("Lapiz", 2.2, 10);
        service.afegirNou(producte);

        producte.setPreu(2.5);

        service.modificar(producte);

        assertEquals(2.5, service.cercaPerId(producte.getId()).getPreu());

    }

    /**
     * Test for modifying a product with an invalid ID. It checks that a
     * ProducteException is thrown.
     */
    @Test
    void testModificarIdInvalid() {
        assertThrows(ProducteException.class, () -> service.modificar(new Producte("boli", 1, 30)));
    }
}
