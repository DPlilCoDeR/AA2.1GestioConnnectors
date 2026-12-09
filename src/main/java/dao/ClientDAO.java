package dao;

import java.util.List;

import model.Client;


public interface ClientDAO {
    /**
     * Creates a new client in the database.
     * @param client
     */
    void create(Client client);
    /**
     * Finds a client by its id.
     * @param id
     * @return
     */
    Client find(int id);
    /**
     * Finds all clients in the database.
     * @return
     */
    List<Client> findAll();
    /**
     * Updates a client in the database.
     * @param client
     */
    void update(Client client);
    /**
     * Deletes a client from the database.
     * @param id
     */
    void delete(int id);
}
