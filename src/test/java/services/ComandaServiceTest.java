package services;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dao.ComandaDAO;
import dao.DataSourceSingleton;
import dao.impl.ClientDAOImpl;
import dao.impl.ComandaDAOImpl;
import dao.impl.ProducteDAOImpl;
import exception.ComandaException;
import model.Client;
import model.Comanda;
import model.Producte;
import service.ClientService;
import service.ComandaService;
import service.ProducteService;

public class ComandaServiceTest {

    private ComandaService service;
    private ComandaDAO dao;
    private ClientService cService;
    private ProducteService pService;
    private static DataSource dataSource;

    @BeforeAll
    public static void setUpBeforeAll() {
        dataSource = DataSourceSingleton.getDataSource();
    }

    @BeforeEach
    void setUp() throws SQLException {
        dao = new ComandaDAOImpl(dataSource);
        service = new ComandaService(dao);

        cService = new ClientService(new ClientDAOImpl(dataSource));
        pService = new ProducteService(new ProducteDAOImpl(dataSource));

        try (Connection con = dataSource.getConnection();
            Statement st = con.createStatement()) {
                st.execute("DELETE FROM comanda_producte");
                st.execute("DELETE FROM comanda");
                st.execute("DELETE FROM producte");
                st.execute("DELETE FROM client");
        } 
    }

    /**
     * 
     * Happy path
     * Test for adding a new comanda. It checks that the comanda is added successfully.
     */
    @Test
    void testCrearNovaComanda() {
        Client client = new Client("John", "john@example.com", "123456789");
        cService.afegirNou(client);

        Producte producte = new Producte("Clavos", 10.0, 3);
        pService.afegirNou(producte);

        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setClient(client);
        comanda.setTotal(10.0);
        comanda.addProducte(producte);

        service.crearNova(comanda);

        assertNotNull(comanda.getId());
    }


    /**
     * Test for creating a new comanda with empty data.
     */
    @Test
    void testCrearNovaComandaBuida() {
        Comanda comanda = new Comanda();
        assertThrows(ComandaException.class, () -> service.crearNova(comanda));
    }

    /**
     * Test for creating a new comanda with null client.
     */
    @Test
    void testCrearNovaComandaClientNull() {
        Producte producte = new Producte("Clavos", 10.0, 3);
        pService.afegirNou(producte);
        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(10.0);
        comanda.setClient(null);
        comanda.addProducte(producte);
    
        assertThrows(ComandaException.class, () -> service.crearNova(comanda));
    }

    /**
     * Test for creating a new comanda with null productes.
     */
    @Test
    void testCrearNovaComandaProductesBuits() {
        Client client = new Client("John","john@example.com","123456789");
        cService.afegirNou(client);
        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(10.0);
        comanda.setClient(client);
    

        assertThrows(ComandaException.class, () -> service.crearNova(comanda));
    }

    /**
     * Happy path
     * Test for searching a comanda by id. It checks that the comanda is found successfully.
     */
    @Test
    void testCercaPerId() {
        Client client = new Client("John", "john@example.com", "123456789");
        cService.afegirNou(client);
        Producte producte = new Producte("Clavos", 10.0, 3);
        pService.afegirNou(producte);
        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(10.0);
        comanda.setClient(client);
        comanda.addProducte(producte);
        service.crearNova(comanda);

        Comanda foundComanda = service.cercaPerId(comanda.getId());
        assertEquals(comanda.getId(), foundComanda.getId());
        assertEquals(comanda.getClient(), foundComanda.getClient());
        assertEquals(comanda.getTotal(), foundComanda.getTotal());

    }

    /**
     * Test for searching a comanda by an id that does not exist. It checks that the appropriate exception is thrown.
     */
    @Test
    void testCercaPerIdInexistent() {
        int id = 999;
        assertThrows(ComandaException.class, () -> service.cercaPerId(id));
    }

    /**
     * Test for searching a comanda by a negative id. It checks that the appropriate exception is thrown.
     */
    @Test
    void testCercaPerIdNegatiu() {
        int id = -1;
        assertThrows(ComandaException.class, () -> service.cercaPerId(id));
    }

    /**
     * Test for searching a comanda by an id of zero. It checks that the appropriate exception is thrown.
     */
    @Test
    void testCercaPerIdZero() {
        int id = 0;
        assertThrows(ComandaException.class, () -> service.cercaPerId(id));
    }

    /**
     * Happy path
     * Test for searching a comanda by a client that has comandes.
     */
    @Test
    void testCercaPerClient() {
        Client client = new Client("John", "john@example.com", "123456789");
        cService.afegirNou(client);
        Producte producte = new Producte("Clavos", 10.0, 3);
        pService.afegirNou(producte);
        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(10.0);
        comanda.setClient(client);
        comanda.addProducte(producte);
        service.crearNova(comanda);
        
        List<Comanda> foundComandes = service.cercaPerClient(client);
        assertFalse(foundComandes.isEmpty());
        assertEquals(1, foundComandes.size());
        assertEquals(comanda.getId(), foundComandes.get(0).getId());
    }

    /**
     * Test for searching a comanda by a client that has no comandes. It checks that the appropriate exception is thrown.
     */
    @Test
    void testCercaPerClientSenseComandes() {
        Client client = new Client("John","john@example.com","123456789");
        assertThrows(ComandaException.class, () -> service.cercaPerClient(client));
    }

    /**
     * Test for searching a comanda by a null client. It checks that the appropriate exception is thrown.
     */
    @Test
    void testCercaPerClientNull() {
        assertThrows(ComandaException.class, () -> service.cercaPerClient(null));
    }

    /**
     * Happy path
     * Test for finding all comandes. It checks that the comandes are found successfully.
     */
    @Test
    void testTrobarTotesComandes() {
        Client client1 = new Client("John", "john@example.com", "123456789");
        
        cService.afegirNou(client1);
        Producte producte1 = new Producte("Clavos", 10.0, 3);
        Producte producte2 = new Producte("Tornillos", 5.0, 5);
        pService.afegirNou(producte1);
        pService.afegirNou(producte2);

        Comanda comanda1 = new Comanda();
        comanda1.setData(LocalDate.now());
        comanda1.setTotal(10.0);
        comanda1.setClient(client1);
        comanda1.addProducte(producte1);
        service.crearNova(comanda1);

        Comanda comanda2 = new Comanda();
        comanda2.setData(LocalDate.now().plusWeeks(3));
        comanda2.setTotal(25.0);
        comanda2.setClient(client1);
        comanda2.addProducte(producte1);
        comanda2.addProducte(producte2);
        service.crearNova(comanda2);



        List<Comanda> foundComandes = service.llistarTotes();
        assertFalse(foundComandes.isEmpty());
        assertEquals(2, foundComandes.size());
    }

    /**
     * Test for finding all comandes when the list is empty. It checks that an empty list is returned.
     */
    @Test
    void testTrobarTotesComandesBuida() {
        List<Comanda> foundComandes = service.llistarTotes();
        assertTrue(foundComandes.isEmpty());
    }

    /**
     * Happy path
     * Test for deleting a comanda. It checks that the comanda is deleted successfully.
     */
    @Test
    void testEsborrarComanda() {
        Client client = new Client("John", "john@example.com", "123456789");
        cService.afegirNou(client);
        Producte producte = new Producte("Clavos", 10.0, 3);
        pService.afegirNou(producte);
        Comanda comanda = new Comanda();
        comanda.setData(LocalDate.now());
        comanda.setTotal(10.0);
        comanda.setClient(client);
        comanda.addProducte(producte);
        service.crearNova(comanda);

        service.esborrar(comanda);
        List<Comanda> foundComandes = service.llistarTotes();
        assertTrue(foundComandes.isEmpty());
    }

    /**
     * Test for deleting a null comanda. It checks that the appropriate exception is thrown.
     */
    @Test
    void testEsborrarComandaNull() {
        assertThrows(ComandaException.class, () -> service.esborrar(null));
    }
}