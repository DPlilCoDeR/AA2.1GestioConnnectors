package dao;

import model.Comanda;

import java.sql.SQLException;
import java.util.List;

public interface ComandaDAO {
    void create(Comanda comanda) throws SQLException;
    Comanda find(int id) throws SQLException;
    List<Comanda> findAll()  throws SQLException;
    void update(Comanda comanda)  throws SQLException;
    void delete(int id)  throws SQLException;
}
