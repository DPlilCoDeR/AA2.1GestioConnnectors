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

    /**
     * Comprova que el client no sigui null i que tingui totes les dades necessàries.
     * @param client
     * @return 
     */
    public boolean comprobarClient(Client client) {
        
        if (client == null
                || (client.getNom() == null || client.getNom().isBlank())
                || (client.getEmail() == null || client.getEmail().isBlank())
                || (client.getTelefon() == null || client.getTelefon().isBlank())) {
            throw new ClientException("Client incorrecte");
        }
        return true;
    }

    /**
     * Afegeix un nou client a la base de dades si és vàlid.
     * @param client
     */
    public void afegirNou(Client client) {
        if(this.comprobarClient(client)){
            this.clientDAO.create(client);
        }
    }

    /**
     * Troba un client per id. L'id ha de ser major o igual a 0.
     * @param id
     * @return
     */
    public Client trobarPerId(int id){
        if (id < 0) throw new ClientException("id incorrecte");

        return this.clientDAO.find(id);
    }

    public Client trobarPerNom(String nom){
        if ( nom == null || nom.isBlank() ) throw new ClientException("nom incorrecte");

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
