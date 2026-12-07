package dao;

import java.sql.SQLException;
import java.util.List;

import model.Client;


public interface ClientDAO {
    void create(Client client) throws SQLException;
    Client find(int id) throws SQLException;
    List<Client> findAll() throws SQLException;
    void update(Client client) throws SQLException;
    void delete(int id) throws SQLException;
}
