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

    private final DataSource dataSource;

    public ProducteDAOImpl(DataSource dataSource) {
        this.dataSource = DataSourceSingleton.getDataSource();
    }


    @Override
    public void create(Producte producte) {
        String sql = "INSERT INTO producte (nom, preu, stock) VALUES (?, ?, ?)";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, producte.getNom());
            ps.setDouble(2, producte.getPreu());
            ps.setInt(3, producte.getStock());

            if (ps.executeUpdate() == 0) {
                throw new ProducteException("Error al crear producte");
            }
        } catch (SQLException ex) {
            throw new ProducteException("Error al crear producte", ex);
        }
    }

    @Override
    public Producte find(int id) {
        String sql = "SELECT id, nom, preu, stock FROM producte WHERE id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new ProducteException("No se ha trobat cap producte amb id: " + id);
                }
                return new Producte(rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getDouble("preu"),
                        rs.getInt("stock"));
            }
        } catch (SQLException ex) {
            throw new ProducteException("Error al obtener producte", ex);
        }
    }

    @Override
    public List<Producte> findAll() {
        String sql = "SELECT * FROM producte";
        List<Producte> productes = new ArrayList<>();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Producte producte = new Producte(rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getDouble("preu"),
                        rs.getInt("stock"));
                productes.add(producte);
            }
        } catch (SQLException ex) {
            throw new ProducteException("Error al obtenir producte", ex);
        }
        return productes;
    }

    @Override
    public void update(Producte producte) {
        String sql = "UPDATE producte SET  nom = ?, preu = ?, stock = ? WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, producte.getNom());
            ps.setDouble(2, producte.getPreu());
            ps.setInt(3, producte.getStock());
            ps.setInt(4, producte.getId());
            if (ps.executeUpdate() == 0) {
                throw new ProducteException("Error al actualizar producte amb id: " + producte.getId());
            }
        } catch (SQLException ex) {
            throw new ProducteException("Error al actualizar producte", ex);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM producte WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new ProducteException("Error al eliminar producte amb id: " + id);
            }
        } catch (SQLException ex) {
            throw new ProducteException("Error al eliminar producte", ex);
        }
    }
}
