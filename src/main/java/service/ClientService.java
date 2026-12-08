package service;

import dao.ClientDAO;
import exception.ClientException;
import model.Client;

import java.util.List;

public class ClientService {

    final private ClientDAO clientDAO;

    public ClientService(ClientDAO clientDAO) {
        this.clientDAO = clientDAO;
    }

    public void afegirNou(Client client) {
        if (client == null
                || client.getNom().isBlank()
                || client.getEmail().isBlank() || client.getTelefon().isBlank()) {
            throw new ClientException("Client incorrecte");
        }
        this.clientDAO.create(client);
    }

    public Client trobarPerId(int id){
        if (id >= 0) throw new ClientException("id incorrecte");

        return this.clientDAO.find(id);
    }

    public Client trobarPerNom(String nom){
        if (nom.isBlank()) throw new ClientException("nom incorrecte");

        List<Client> clients = this.clientDAO.findAll();
        for (Client client : clients) {
            if (client.getNom().equals(nom)) {
                return client;
            }
        }
        throw new ClientException("Client no trobat");
    }

    public List<Client> llistarTots(){
        return this.clientDAO.findAll();
    }

    public void modificar(Client client) {
        this.clientDAO.update(client);
    }
}
