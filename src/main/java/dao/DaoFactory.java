package dao;

import dao.DataSourceSingleton;
import dao.impl.ClientDAOImpl;
import dao.impl.ComandaDAOImpl;
import dao.impl.ProducteDAOImpl;

import javax.sql.DataSource;

public class DaoFactory {

    private static DaoFactory instance;

    private DaoFactory() {}


    public static DaoFactory getInstance() {
        if (instance == null) {
            instance = new DaoFactory();
        }
        return instance;
    }



    public ProducteDAO getProducteDAO() {return new ProducteDAOImpl(DataSourceSingleton.getDataSource());}
    public ClientDAO getClientDAO(){return new ClientDAOImpl(DataSourceSingleton.getDataSource());}
    public ComandaDAO getComandaDAO(){return new ComandaDAOImpl(DataSourceSingleton.getDataSource());}

}
