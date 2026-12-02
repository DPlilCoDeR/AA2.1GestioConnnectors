package dao.impl;

import dao.ClientDAO;
import dao.ComandaDAO;
import dao.DataSourceSingleton;
import dao.ProducteDAO;
import exception.ComandaException;
import model.Client;
import model.Comanda;
import model.Producte;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ComandaDAOImpl implements ComandaDAO {

    private final DataSource dataSource;

    public ComandaDAOImpl() {
        this.dataSource = DataSourceSingleton.getDataSource();
    }


    @Override
    public void create(Comanda comanda) throws SQLException {
        String sql = "INSERT INTO comanda (data, total, client, productes) VALUES (?, ?, ?, ?)";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, comanda.getData().toString());
            ps.setDouble(2, comanda.getTotal());
            ps.setInt(3, comanda.getClient().getId());
            ps.setString(4, comanda.getProductes().toString());


            if(ps.executeUpdate() == 0){
                throw new ComandaException("Error al crear comanda");
            }
        }
    }

    @Override
    public Comanda find(int id) throws SQLException {
        String sql = "SELECT c.id, c.data, c.total, c.client, " +
                "p.id, p.nom, p.preu, p.stock " +
                "FROM comanda c " +
                "LEFT JOIN comanda_producte cp " +
                "ON c.id = cp.comanda_id " +
                "LEFT JOIN producte p " +
                "ON cp.producte_id = p.id " +
                "WHERE c.id = ?";

        Comanda comanda = null;
        ClientDAO clientDAO = new ClientDAOImpl();


        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);){

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                if(comanda == null) {
                    comanda = new Comanda();
                    comanda.setId(rs.getInt("c.id"));
                    comanda.setData(LocalDate.parse(rs.getString("c.data")));
                    comanda.setTotal(rs.getDouble("c.total"));
                    comanda.setClient(clientDAO.find(rs.getInt("c.client")));
                    int producteId = rs.getInt("p.id");
                    if (!rs.wasNull()) {
                        Producte producte = new Producte();
                        producte.setId(producteId);
                        producte.setNom(rs.getString("p.nom"));
                        producte.setPreu(rs.getDouble("p.preu"));
                        producte.setStock(rs.getInt("p.stock"));
                        comanda.addProducte(producte);
                    }
                }
            }
            if(comanda == null) {
                throw new ComandaException("No se ha trobat cap comanda amb id: " + id);
            }
            return comanda;
        }
    }

    @Override
    public List<Comanda> findAll() throws SQLException {
        String sql = "SELECT c.id, c.data, c.total, c.client, " +
                "p.id, p.nom, p.preu, p.stock " +
                "FROM comanda c " +
                "LEFT JOIN comanda_producte cp " +
                "ON c.id = cp.comanda_id " +
                "LEFT JOIN producte p " +
                "ON cp.producte_id = p.id; ";

        List<Comanda> comandas = new ArrayList<>();
        Comanda comanda = null;
        ClientDAO clientDAO = new ClientDAOImpl();


        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);){


            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                if(comanda == null) {
                    comanda = new Comanda();
                    comanda.setId(rs.getInt("c.id"));
                    comanda.setData(LocalDate.parse(rs.getString("c.data")));
                    comanda.setTotal(rs.getDouble("c.total"));
                    comanda.setClient(clientDAO.find(rs.getInt("c.client")));
                    int producteId = rs.getInt("p.id");
                    if (!rs.wasNull()) {
                        Producte producte = new Producte();
                        producte.setId(producteId);
                        producte.setNom(rs.getString("p.nom"));
                        producte.setPreu(rs.getDouble("p.preu"));
                        producte.setStock(rs.getInt("p.stock"));
                        comanda.addProducte(producte);
                    }
                }
                comandas.add(comanda);
            }
            if(comandas == null) {
                throw new ComandaException("No se ha trobat cap comanda");
            }
            return comandas;
        }
    }

    @Override
    public void update(Comanda comanda) throws SQLException {
        String sql = "UPDATE comanda SET  data = ?, total = ?, client = ?, WHERE id = ?";
        String deleteSql =  "DELETE FROM comanda_producte WHERE comanda_id = ?";
        String insertProductesSql = "INSERT INTO comanda_producte (comanda_id, producte_id) VALUES (?, ?)";

        try (Connection connection = dataSource.getConnection()){
            connection.setAutoCommit(false);

            try{
                try(PreparedStatement ps = connection.prepareStatement(sql)) {
                    ps.setString(1, comanda.getData().toString());
                    ps.setDouble(2, comanda.getTotal());
                    ps.setInt(3, comanda.getClient().getId());
                    ps.setInt(4, comanda.getId());
                    if(ps.executeUpdate() == 0){
                        throw new ComandaException("Error al actualizar comanda amb id: " + comanda.getId());
                    }

                    try(PreparedStatement psDelete = connection.prepareStatement(deleteSql)) {
                        psDelete.setInt(1, comanda.getId());
                        psDelete.executeUpdate();
                    }

                    try(PreparedStatement psInsert = connection.prepareStatement(insertProductesSql)) {
                        for(Producte producte : comanda.getProductes()){
                            psInsert.setInt(1, comanda.getId());
                            psInsert.setInt(2, producte.getId());
                            psInsert.addBatch();
                        }
                        psInsert.executeBatch();
                    }
                }
                connection.commit();

            } catch (ComandaException e) {
                connection.rollback();
                throw new RuntimeException("error actualitzant la comanda amb id:  " + comanda.getId(), e);
            } finally {
                connection.setAutoCommit(true);
            }

        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM comanda WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            if(ps.executeUpdate() == 0){
                throw new ComandaException("Error al eliminar comanda amb id: " + id);
            }
        }
    }
}
