package service;

import dao.DaoFactory;
import dao.ProducteDAO;

public class ProducteService {

    private ProducteDAO producteDAO;

    public ProducteService() {
        this.producteDAO = DaoFactory.getInstance().getProducteDAO();
    }
}
