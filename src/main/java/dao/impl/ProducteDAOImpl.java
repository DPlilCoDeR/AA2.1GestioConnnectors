package dao.impl;

import dao.DataSourceSingleton;
import dao.ProducteDAO;
import exception.ProducteException;
import model.Producte;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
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

                if(ps.executeUpdate() == 0){
                    throw new ProducteException("Error al crear producte");
                }
        }
    }

    @Override
    public Producte find(int id) throws SQLException {
        String sql = "SELECT * FROM producte WHERE id VALUES = ?";

        try (Connection con = dataSource.getConnection()){
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if(!rs.next()){
                throw new ProducteException("No se ha trobat cap producte");
            }
            return new Producte(rs.getInt("id"), rs.getString("nom"), rs.getDouble("preu"), rs.getInt("stock")); }


    }

    @Override
    public List<Producte> findAll() throws SQLException {
        String sql = "SELECT * FROM producte";
        List<Producte> productes = new ArrayList<>();

        try (Connection con = dataSource.getConnection()){
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                Producte producte = new Producte(rs.getInt("id"), rs.getString("nom"), rs.getDouble("preu"), rs.getInt("stock"));
                productes.add(producte);
            }
        }
        return productes;
    }

    @Override
    public void update(Producte producte) {
        String sql = "UPDATE "

    }

    @Override
    public void delete(int id) {

    }
}
