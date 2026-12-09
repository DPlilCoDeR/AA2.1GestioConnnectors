package services;

import java.sql.Statement;
import java.util.List;
import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import dao.ClientDAO;
import dao.DataSourceSingleton;
import dao.impl.ClientDAOImpl;
import exception.ClientException;
import model.Client;
import service.ClientService;

public class ClientServiceTest {

    private ClientService service;
    private ClientDAO dao;
    private static DataSource dataSource;

    @BeforeAll
    public static void setUpBeforeAll() {
        dataSource = DataSourceSingleton.getDataSource();
    }

    @BeforeEach
    void setUp() {
        dao = new ClientDAOImpl(dataSource);
        service = new ClientService(dao);

        try (Connection con = dataSource.getConnection();
            Statement st = con.createStatement()) {
                st.execute("DELETE FROM comanda_producte");
                st.execute("DELETE FROM client");
                st.execute("DELETE FROM comanda");
                st.execute("DELETE FROM producte");
        } catch (SQLException e) {
            throw new ClientException("Error netejant la base de dades");
        }
    }

    /**
     * Happy path test for adding a new client. It checks that the client is added successfully and has a non-null ID.
     */
    @Test
    void testAfegirNouClient() {
        Client client = new Client("John Doe", "john@example.com","123456789");
        service.afegirNou(client);
        assertNotNull(client.getId());
    }

    /**
     * Test for adding a new client with a null name. It checks that a ClientException is thrown.
     */
    @Test
    void testAfegirNouClientNomBuit() {
        Client client = new Client("", "john@example.com","123456789");
        assertThrows(ClientException.class, () -> service.afegirNou(client));
    }
    
    /**
     * Test for adding a new client with a null name. It checks that a ClientException is thrown.
     */
    @Test
    void testAfegirNouClientNomNull() {
        Client client = new Client(null, "john@example.com", "123456789");
        assertThrows(ClientException.class, () -> service.afegirNou(client));
    }

    /**
     * Test for adding a new client with a null phone number. It checks that a ClientException is thrown.
     */
    @Test
    void testAfegirNouClientTelefonBuit() {
        Client client = new Client("John Doe", "john@example.com", "");
        assertThrows(ClientException.class, () -> service.afegirNou(client));
    }


    /**
     * Test for adding a new client with a null phone number. It checks that a ClientException is thrown.
     */
    @Test
    void testAfegirNouClientTelefonNull() {
        Client client = new Client("John Doe", "john@example.com", null);
        assertThrows(ClientException.class, () -> service.afegirNou(client));
    }

    /**
     * Test for adding a new client with a null email. It checks that a ClientException is thrown.
     */
    @Test
    void testAfegirNouClientEmailBuit() {
        Client client = new Client("John Doe", "","123456789");
        assertThrows(ClientException.class, () -> service.afegirNou(client));
    }

    /**
     * Test for adding a new client with a null email. It checks that a ClientException is thrown.
     */
    @Test
    void testAfegirNouClientEmailNull() {
        Client client = new Client("John Doe", null, "123456789");
        assertThrows(ClientException.class, () -> service.afegirNou(client));
    }

    /**
     * Happy path
     * Test for finding a client by ID. It checks that the client is found correctly.
     */
    @Test
    void testTrobarPerIdClient() {
        Client client = new Client("John Doe", "john@example.com", "123456789");
        service.afegirNou(client);
        Client foundClient = service.trobarPerId(client.getId());
        assertEquals(client, foundClient);
    }

    /**
     * Test for finding a client by ID with a negative ID. It checks that a ClientException is thrown.
     */
    @Test
    void testTrobarPerIdClientNegatiu() {
        int id = -1;
        assertThrows(ClientException.class, () -> service.trobarPerId(id));
    }

    /**
     * Test for finding a client by ID with a non-existent ID. It checks that a ClientException is thrown.
     */
    @Test
    void testTrobarPerIdClientNoExistent() {
        int id = 9999;
        assertThrows(ClientException.class, () -> service.trobarPerId(id));
    }

    @Test
    void testTrobarPerNomClient() {
        Client client = new Client("John Doe", "john@example.com", "123456789");
        service.afegirNou(client);
        Client foundClient = service.trobarPerNom(client.getNom());
        assertEquals(client.getNom(), foundClient.getNom());
    }


    /**
     * Test for finding a client by name with a blank name. It checks that a ClientException is thrown.
     */
    @Test
    void testTrobarPerNomClientBuit() {
        String nom = "";
        assertThrows(ClientException.class, () -> service.trobarPerNom(nom));
    }

    /**
     * Test for finding a client by name with a null name. It checks that a ClientException is thrown.
     */
    @Test
    void testTrobarPerNomClientNull() {
        String nom = null;
        assertThrows(ClientException.class, () -> service.trobarPerNom(nom));
    }

    /**
     * Test for finding a client by name with a non-existent name. It checks that a ClientException is thrown.
     */
    @Test
    void testTrobarPerNomClientNoExistent() {
        Client client = new Client("John Doe", "john@example.com", "123456789");
        service.afegirNou(client);
        String nom = "Fulano";

        assertThrows(ClientException.class, () -> service.trobarPerNom(nom));
    }


    /**
     * Test for finding all clients. It checks that all clients are returned correctly.
     */
    @Test
    void testTrobarTotsClients() {
        Client client1 = new Client("John Doe", "john@example.com", "123456789");
        Client client2 = new Client("Jane Doe", "jane@example.com", "987654321");
        service.afegirNou(client1);
        service.afegirNou(client2);
        List<Client> clients = service.llistarTots();
        assertEquals(2, clients.size());
    }

    /**
     * Test for finding all clients when there are no clients. It checks that an empty list is returned.
     */
    @Test
    void testTrobarTotsClientsBuid() {
        List<Client> clients = service.llistarTots();
        assertEquals(0, clients.size());
    }

    /**
     * Happy path
     * Test for modifying a client. It checks that the client is modified correctly.
     */
    @Test
    void testModificarClient() {
        Client client = new Client("John", "john@example.com", "123456789");
        service.afegirNou(client);
        client.setNom("Jane");
        service.modificar(client);
        Client foundClient = service.trobarPerId(client.getId());
        assertEquals(client.getNom(), foundClient.getNom());
    }

    /**
     * Test for modifying a client that does not exist. It checks that a ClientException is thrown.
     */
    @Test
    void testModificarClientNoExistent() {
        Client client = new Client("John", "john@example.com", "123456789");
        assertThrows(ClientException.class, () -> service.modificar(client));
    }
}
