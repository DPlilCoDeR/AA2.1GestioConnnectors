package dao.impl;

import dao.DataSourceSingleton;
import exception.ClientException;
import model.Client;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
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

    /**
     * Happy path
     * Test for creating a client. It checks that the client is created successfully.
     */
    @Test
    void testCreateClient() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);

        int id = client.getId();

        Client cGuardat = dao.find(id);

        assertEquals(client, cGuardat);
        assertEquals(client.getNom(), cGuardat.getNom());
        assertEquals(client.getEmail(), cGuardat.getEmail());
        assertEquals(client.getTelefon(), cGuardat.getTelefon());
    }

    /**
     * Happy path
     * Test for finding a client. It checks that the client is found successfully.
     */
    @Test
    void testFindClient() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);

        int id = client.getId();

        assertEquals(client, dao.find(id));
    }

    /**
     * Test for finding a client that does not exist. It checks that a ClientException is thrown.
     */
    @Test
    void testFindClientException() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);
        int id = 999;

        assertThrows(ClientException.class, () -> dao.find(id));
    }

    /**
     * Happy path
     * Test for updating a client. It checks that the client is updated successfully.
     */
    @Test
    void testUpdateClient() {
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

    /**
     * Test for updating a client that does not exist. It checks that a ClientException is thrown.
     */
    @Test
    void testUpdateClientException() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);
        int id = 999;

        Client clientUpdate = new Client(id, client.getNom(), "Doe@mail.cat", client.getTelefon());

        assertThrows(ClientException.class, () -> dao.update(clientUpdate));
    }

    /**
     * Happy path
     * Test for deleting a client. It checks that the client is deleted successfully.
     */
    @Test
    void testDeleteClient() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);
        int id = client.getId();

        dao.delete(id);
        assertTrue(dao.findAll().isEmpty());
    }

    /**
     * Test for deleting a client that does not exist. It checks that a ClientException is thrown.
     */
    @Test
    void testDeleteClientException() {
        Client client = new Client("John", "john@mail.com", "123456789");
        dao.create(client);
        int id = 999;

        assertThrows(ClientException.class, () -> dao.delete(id));
    }

    /**
     * Happy path
     * Test for finding all clients. It checks that all clients are found successfully.
     */
    @Test
    void testFindAllClients() {
        Client client = new Client("Juan", "juan@mail.com", "123456789");
        Client client1 = new Client("titius", "titius@mail.com", "123456789");

        dao.create(client);
        dao.create(client1);
        List<Client> clients = dao.findAll();

        assertEquals(2, clients.size());
    }

    /**
     * Test for finding all clients when the list is empty. It checks that an empty list is returned.
     */
    @Test
    void testFindAllClientsBuit() {
        List<Client> clients = dao.findAll();
        assertTrue(clients.isEmpty());
    }
}
