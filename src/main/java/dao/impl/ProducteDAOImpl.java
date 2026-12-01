package dao.impl;

import dao.DataSourceSingleton;
import dao.ProducteDAO;
import exception.ProducteException;
import model.Producte;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class ProducteDAOImpl implements ProducteDAO {

    private DataSource dataSource;

    public ProducteDAOImpl() {
        this.dataSource = DataSourceSingleton.getDataSource();
    }


    @Override
    public void create(Producte producte) throws SQLException {
        String sql = "INSERT INTO producte (nom, preu, stock) VALUES (?, ?, ?)";

        try (Connection con = dataSource.getConnection()){
            PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, producte.getNom());
                ps.setDouble(2, producte.getPreu());
                ps.setInt(3, producte.getStock());

                ps.executeUpdate();
        }
    }

    @Override
    public Producte find(int id) {
        return null;
    }

    @Override
    public List<Producte> findAll() {
        return List.of();
    }

    @Override
    public void update(Producte producte) {

    }

    @Override
    public void delete(int id) {

    }
}
