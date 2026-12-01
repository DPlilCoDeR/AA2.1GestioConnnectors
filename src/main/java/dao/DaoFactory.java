package dao;

import dao.impl.ClientDAOImpl;
import dao.impl.ComandaDAOImpl;
import dao.impl.ProducteDAOImpl;

public class DaoFactory {

    private static DaoFactory instance;

    private ProducteDAO producteDAO;
    private ClientDAO clientDAO;
    private ComandaDAO comandaDAO;

    private DaoFactory() {
        this.producteDAO = new ProducteDAOImpl();
        this.clientDAO = new ClientDAOImpl();
        this.comandaDAO = new ComandaDAOImpl();

    }

    public static DaoFactory getInstance() {
        if (instance == null) {
            instance = new DaoFactory();
        }
        return instance;
    }

    public ProducteDAO getProducteDAO() {return producteDAO;}
    public ClientDAO getClientDAO(){return clientDAO;}
    public ComandaDAO getComandaDAO(){return comandaDAO;}

}
