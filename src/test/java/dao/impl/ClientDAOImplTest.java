package dao.impl;

import dao.DataSourceSingleton;
import exception.ClientException;
import model.Client;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.lang.ref.Cleaner;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ClientDAOImplTest {

    private static DataSource dataSource;
    private ClientDAOImpl dao;

    @BeforeAll
    public static void beforeAll() {
        dataSource = DataSourceSingleton.getDataSource();
    }

    @BeforeEach
    void beforeEach() throws SQLException {
        dao = new ClientDAOImpl(dataSource);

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
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);

        int id = client.getId();

        Client cGuardat = dao.find(id);

        assertEquals(client, cGuardat);
        assertEquals(client.getNom(), cGuardat.getNom());
        assertEquals(client.getEmail(), cGuardat.getEmail());
        assertEquals(client.getTelefon(), cGuardat.getTelefon());
    }

    @Test
    void findTest() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);

        int id = client.getId();

        assertEquals(client, dao.find(id));
    }

    @Test
    void findTestException() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);
        int id = 999;

        assertThrows(ClientException.class, () -> dao.find(id));
    }

    @Test
    void updateTest() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);
        int id = client.getId();

        Client clientUpdate = new Client(id, client.getNom(), "Doe@mail.cat", client.getTelefon());
        dao.update(clientUpdate);

        Client cGuardat = dao.find(id);
        assertEquals(client.getNom(), cGuardat.getNom());
        assertEquals(client.getTelefon(), cGuardat.getTelefon());
        assertEquals(clientUpdate.getEmail(), cGuardat.getEmail());
    }

    @Test
    void updateTestException() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);
        int id = 999;

        Client clientUpdate = new Client(id, client.getNom(), "Doe@mail.cat", client.getTelefon());

        assertThrows(ClientException.class, () -> dao.update(clientUpdate));
    }

    @Test
    void deleteTest() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);
        int id = client.getId();

        dao.delete(id);
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void deleteTestException() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);
        int id = 999;

        assertThrows(ClientException.class, () -> dao.delete(id));
    }

    @Test
    void findAllTest() {
        Client client = new Client("Juan", "juan@mail.com", "123456789");
        Client client1 = new Client("titius", "titius@mail.com", "123456789");

        dao.create(client);
        dao.create(client1);
        List<Client> clients = dao.findAll();

        assertEquals(2, clients.size());
    }
    @Test
    void findAllTestException() {

    }
}
