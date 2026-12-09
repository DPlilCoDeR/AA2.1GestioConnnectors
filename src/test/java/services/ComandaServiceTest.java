package services;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import dao.ComandaDAO;
import dao.DataSourceSingleton;
import dao.impl.ComandaDAOImpl;
import exception.ClientException;
import service.ComandaService;

public class ComandaServiceTest {

    private ComandaService service;
    private ComandaDAO dao;
    private static DataSource dataSource;

    @BeforeAll
    public static void setUpBeforeAll() {
        dataSource = DataSourceSingleton.getDataSource();
    }

    @BeforeEach
    void setUp() {
        dao = new ComandaDAOImpl(dataSource);
        service = new ComandaService(dao);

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

    @
}
