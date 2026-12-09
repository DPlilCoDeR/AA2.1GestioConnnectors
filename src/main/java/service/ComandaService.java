package service;

import dao.ComandaDAO;
import exception.ComandaException;
import model.Client;
import model.Comanda;

import java.util.ArrayList;
import java.util.List;


public class ComandaService {

    final private ComandaDAO comandaDAO;

    public ComandaService(ComandaDAO comandaDAO) {
        this.comandaDAO = comandaDAO;
    }

    public void crearNova(Comanda comanda) {
        if (comanda.getClient() == null || (comanda.getProductes().isEmpty() || comanda.getProductes() == null)) {
            throw new ComandaException("La comanda esta buida");
        }
        this.comandaDAO.create(comanda);
    }

    public Comanda cercaPerId(int id) {
        if (id <= 0) {
            throw new ComandaException("El id es incorrecte");
        }
        return this.comandaDAO.find(id);
    }

    public List<Comanda> cercaPerClient(Client client) {
        if (client == null) {
            throw new ComandaException("El client es incorrecte");
        }

        List<Comanda> comandasClient = new ArrayList<>();

        List<Comanda> comandas = this.comandaDAO.findAll();
        for (Comanda comanda : comandas) {
            if (comanda.getClient().equals(client)) {
                    comandasClient.add(comanda);
                }
        }
        if (comandas.isEmpty()) {
            throw new ComandaException("Aquest client no te cap comanda");
        }
        return comandasClient;
    }

    public List<Comanda> llistarTotes() {
        return this.comandaDAO.findAll();
    }

    public void esborrar(Comanda comanda) {
        if (comanda == null) {
            throw new ComandaException("La comanda esta buida");
        }
        this.comandaDAO.delete(comanda.getId());
    }
}
