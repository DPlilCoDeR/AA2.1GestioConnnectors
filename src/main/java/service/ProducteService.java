package service;

import dao.ProducteDAO;
import exception.ProducteException;
import model.Producte;

import java.util.List;

public class ProducteService {

    final private ProducteDAO producteDAO;

    public ProducteService(ProducteDAO producteDAO) {
        this.producteDAO = producteDAO;
    }

    public void afegirNou(Producte producte) {
        if (producte.getNom() == null
                || producte.getNom().isBlank()
                || producte.getPreu() < 0
                || producte.getStock() < 0) {
            throw new ProducteException("producte incorrecte");
        }
        this.producteDAO.create(producte);
    }

    public Producte cercaPerId(int id) {

        if (id <= 0) {
            throw new ProducteException("ID incorrecte");
        }

        return this.producteDAO.find(id);
    }

    public Producte cercaPerNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new ProducteException("nom incorrecte");
        }
        List<Producte> productes = this.producteDAO.findAll();
        for (Producte p : productes) {
            if (p.getNom().equals(nom)) return p;
        }
        throw new ProducteException("producte no trobat pre nom");
    }

    public void incrementarStock(int id, int incrementStock) {
        if (id <= 0 ||  incrementStock < 0) {
            throw new ProducteException("ID o stock incorrecte");
        }
        Producte producte = this.producteDAO.find(id);
        producte.setStock(producte.getStock() + incrementStock);
        this.producteDAO.update(producte);
    }

    public List<Producte> llistarTots() {
        return this.producteDAO.findAll();
    }

    public void modificar(Producte producte) {
        if (producte.getId() == null
                || producte.getNom().isEmpty()
                || producte.getPreu() < 0
                || producte.getStock() < 0) {
            throw new ProducteException("producte incorrecte");
        }
        this.producteDAO.update(producte);
    }
}
