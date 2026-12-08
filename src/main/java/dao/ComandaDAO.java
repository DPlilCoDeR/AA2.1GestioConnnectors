package dao;

import model.Comanda;

import java.util.List;

public interface ComandaDAO {
    void create(Comanda comanda);
    Comanda find(int id);
    List<Comanda> findAll();
    void update(Comanda comanda);
    void delete(int id);
}
