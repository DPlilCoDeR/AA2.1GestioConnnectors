package DAO;

import java.util.List;

import model.Client;


public interface ClientDAO {
    void create(Client client);
    Client find(int id);
    List<Client> findAll();
    void update(Client client);
    void delete(int id);
}
