package dao;

import model.Producte;

import java.sql.SQLException;
import java.util.List;

public interface ProducteDAO {
    void create(Producte producte) throws SQLException;
    Producte find(int id) throws SQLException;
    List<Producte> findAll() throws SQLException;
    void update(Producte producte) throws SQLException;
    void delete(int id) throws SQLException;
}
