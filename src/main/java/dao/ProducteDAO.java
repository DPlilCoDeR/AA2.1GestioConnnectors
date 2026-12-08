package dao;

import model.Producte;

import java.sql.SQLException;
import java.util.List;

public interface ProducteDAO {
    void create(Producte producte);
    Producte find(int id);
    List<Producte> findAll();
    void update(Producte producte);
    void delete(int id);
}
