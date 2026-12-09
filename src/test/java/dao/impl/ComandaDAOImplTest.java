package dao.impl;

import dao.ClientDAO;
import dao.ComandaDAO;
import dao.DataSourceSingleton;
import dao.ProducteDAO;
import exception.ComandaException;
import model.Client;
import model.Comanda;
import model.Producte;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;


import static org.junit.jupiter.api.Assertions.*;

public class ComandaDAOImplTest {

    private static DataSource dataSource;
    private ComandaDAO dao;
    private ProducteDAO pDao;
    private ClientDAO cDao;



    @BeforeAll
    static void beforeAll() {
        dataSource = DataSourceSingleton.getDataSource();
    }

    @BeforeEach
    void beforeEach() throws SQLException {
        dao = new ComandaDAOImpl(dataSource);
        pDao = new ProducteDAOImpl(dataSource);
        cDao = new ClientDAOImpl(dataSource);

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
        Client client = new Client("Ana", "ana@mail.com", "123456789");
        cDao.create(client);

        Producte producte = new Producte("Tornillo", 1.0, 5);
        pDao.create(producte);

        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(1.0);
        comanda.setClient(client);
        comanda.addProducte(producte);

        dao.create(comanda);

        assertFalse(dao.findAll().isEmpty());
    }

    @Test
    void findTest() {
        Client client = new Client(1,"Ana", "ana@mail.com", "123456789");
        cDao.create(client);

        Producte producte = new Producte(1, "Tornillo", 1.0, 5);
        pDao.create(producte);

        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(1.0);
        comanda.setClient(client);
        comanda.addProducte(producte);

        dao.create(comanda);

        int comandaId = 1;

        assertEquals(1, dao.find(comandaId).getId());
    }

    @Test
    void findTestException(){
        Client client = new Client(1,"Ana", "ana@mail.com", "123456789");
        cDao.create(client);

        Producte producte = new Producte("Tornillo", 1.0, 5);
        pDao.create(producte);

        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(1.0);
        comanda.setClient(client);
        comanda.addProducte(producte);

        dao.create(comanda);

        int comandaId = 9999;

        assertThrows(ComandaException.class, () -> dao.find(comandaId));

    }

    @Test
    void findAllTest() {
        Client client = new Client(1,"Ana", "ana@mail.com", "123456789");
        cDao.create(client);

        Producte producte = new Producte(1, "Tornillo", 1.0, 5);
        pDao.create(producte);

        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(1.0);
        comanda.setClient(client);
        comanda.addProducte(producte);

        Comanda comanda2 = new Comanda();
        comanda2.setData(LocalDate.now().plusDays(1));
        comanda2.setTotal(2.0);
        comanda2.setClient(client);
        comanda2.addProducte(producte);

        dao.create(comanda);
        dao.create(comanda2);

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void updateTest() {
        Client client = new Client(1,"Ana", "ana@mail.com", "123456789");
        cDao.create(client);

        Producte producte = new Producte( "Tornillo", 1.0, 5);
        Producte producte2 = new Producte("Tuerca", 2.0, 4);
        pDao.create(producte);
        pDao.create(producte2);


        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(1.0);
        comanda.setClient(client);
        comanda.addProducte(producte);
        comanda.addProducte(producte2);

        dao.create(comanda);

        int id = comanda.getId();

        Comanda comanda2 = new Comanda();
        comanda2.setId(id);
        comanda2.setData(LocalDate.now().plusDays(1));
        comanda2.setTotal(2.0);
        comanda2.setClient(client);
        comanda2.addProducte(producte);
        comanda2.addProducte(producte2);

        dao.update(comanda2);

        Comanda cUpdated = dao.find(comanda.getId());

        assertEquals(2.0, cUpdated.getTotal());
        assertEquals(LocalDate.now().plusDays(1), cUpdated.getData());
        assertEquals(client.getId(), cUpdated.getClient().getId());
        assertEquals(2, cUpdated.getProductes().size());
    }

    @Test
    void deleteTest() {
        Client client = new Client(1,"Ana", "ana@mail.com", "123456789");
        cDao.create(client);

        Producte producte = new Producte( "Tornillo", 1.0, 5);
        Producte producte2 = new Producte("Tuerca", 2.0, 4);
        pDao.create(producte);
        pDao.create(producte2);


        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(1.0);
        comanda.setClient(client);
        comanda.addProducte(producte);
        comanda.addProducte(producte2);

        dao.create(comanda);

        int id = comanda.getId();

        dao.delete(id);

        assertTrue(dao.findAll().isEmpty());
        assertThrows(ComandaException.class, () -> dao.delete(999));
    }
}
