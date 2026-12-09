package dao.impl;

import dao.ComandaDAO;
import exception.ComandaException;
import model.Client;
import model.Comanda;
import model.Producte;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ComandaDAOImpl implements ComandaDAO {

    private final DataSource dataSource;

    public ComandaDAOImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }


    @Override
    public void create(Comanda comanda) {
        String sql = "INSERT INTO comanda (data, total, client) VALUES (?, ?, ?)";
        String sqlProductes = "INSERT INTO comanda_producte (comanda_id, producte_id) VALUES (?, ?)";

        try (Connection con = dataSource.getConnection()){
            con.setAutoCommit(false);

            try(PreparedStatement ps = con.prepareStatement(sql,  PreparedStatement.RETURN_GENERATED_KEYS)) {

                int comandaId;

                ps.setDate(1, Date.valueOf(comanda.getData()));
                ps.setDouble(2, comanda.getTotal());
                ps.setInt(3, comanda.getClient().getId());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new ComandaException("No se ha obtingut el id de la comanda");
                    }
                    comandaId = keys.getInt(1);
                }

                if(!comanda.getProductes().isEmpty()){
                    try (PreparedStatement psProductes = con.prepareStatement(sqlProductes)) {
                        for(Producte producte : comanda.getProductes()){
                            psProductes.setInt(1, comandaId);
                            psProductes.setInt(2, producte.getId());
                            psProductes.addBatch();
                        }
                        psProductes.executeBatch();
                    }
                }

                con.commit();
                comanda.setId(comandaId);


            } catch (SQLException | ComandaException e) {
                con.rollback();
                throw new ComandaException("Error al crear comanda", e);
            }
        }catch (SQLException e){
            throw new ComandaException("error conectant a la db",e);
        }

    }

    @Override
    public Comanda find(int id) {
        String sql = "SELECT c.id AS comanda_id, c.data, c.total, " +
                "cl.id AS client_id, cl.nom AS client_nom, " +
                "cl.email AS client_email, cl.telefon AS client_telefon, " +
                "p.id AS producte_id, p.nom AS producte_nom, p.preu, p.stock " +
                "FROM comanda c " +
                "LEFT JOIN client cl ON c.client = cl.id " +
                "LEFT JOIN comanda_producte cp ON c.id = cp.comanda_id " +
                "LEFT JOIN producte p ON cp.producte_id = p.id " +
                "WHERE c.id = ?";

        Comanda comanda = null;


        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);){

            ps.setInt(1, id);
            try(ResultSet rs = ps.executeQuery();){
                while(rs.next()){
                    if(comanda == null) {
                        comanda = new Comanda();
                        comanda.setId(rs.getInt("comanda_id"));
                        comanda.setData(rs.getDate("data").toLocalDate());
                        comanda.setTotal(rs.getDouble("total"));

                        int clientId = rs.getInt("client_id");
                        if(!rs.wasNull()){
                            Client client = new Client(clientId,
                                    rs.getString("client_nom"),
                                    rs.getString("client_email"),
                                    rs.getString("client_telefon")
                            );
                            comanda.setClient(client);
                        }
                    }
                    int producteId = rs.getInt("producte_id");
                    if (!rs.wasNull()) {
                        Producte producte = new Producte();
                        producte.setId(producteId);
                        producte.setNom(rs.getString("producte_nom"));
                        producte.setPreu(rs.getDouble("preu"));
                        producte.setStock(rs.getInt("stock"));
                        comanda.addProducte(producte);
                    }
                }
            }

            if(comanda == null) {
                throw new ComandaException("No se ha trobat cap comanda amb id: " + id);
            }
            return comanda;
        } catch (SQLException e) { throw new ComandaException("Error al obtener comanda", e); }
    }

    @Override
    public List<Comanda> findAll() {
        String sql = "SELECT c.id AS comanda_id, c.data, c.total, " +
                "cl.id AS client_id, cl.nom AS client_nom, " +
                "cl.email AS client_email, cl.telefon AS client_telefon, " +
                "p.id AS producte_id, p.nom AS producte_nom, p.preu, p.stock " +
                "FROM comanda c " +
                "LEFT JOIN client cl ON c.client = cl.id " +
                "LEFT JOIN comanda_producte cp ON c.id = cp.comanda_id " +
                "LEFT JOIN producte p ON cp.producte_id = p.id " +
                "ORDER BY c.id";

        List<Comanda> comandas = new ArrayList<>();
        Comanda comanda = null;

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);){

            try(ResultSet rs = ps.executeQuery();){
                int idActual = -1;
                while(rs.next()){
                    int comandaId = rs.getInt("comanda_id");
                    if(comanda == null || comandaId != idActual) {
                        comanda = new Comanda();
                        comanda.setId(comandaId);
                        comanda.setData(rs.getDate("data").toLocalDate());
                        comanda.setTotal(rs.getDouble("total"));


                        int clientId = rs.getInt("client_id");
                        if(!rs.wasNull()){
                            Client client = new Client(clientId,
                                    rs.getString("client_nom"),
                                    rs.getString("client_email"),
                                    rs.getString("client_telefon")
                            );
                            comanda.setClient(client);
                        }

                        comandas.add(comanda);
                        idActual = comandaId;
                    }
                    int producteId = rs.getInt("producte_id");
                    if (!rs.wasNull()) {
                        Producte producte = new Producte();
                        producte.setId(producteId);
                        producte.setNom(rs.getString("producte_nom"));
                        producte.setPreu(rs.getDouble("preu"));
                        producte.setStock(rs.getInt("stock"));
                        comanda.addProducte(producte);
                    }
                }
            }
            return comandas;
        } catch (SQLException e) { throw new ComandaException("Error al obtener comanda", e); }
    }

    @Override
    public void update(Comanda comanda) {
        String sql = "UPDATE comanda SET  data = ?, total = ?, client = ? WHERE id = ?";
        String deleteSql =  "DELETE FROM comanda_producte WHERE comanda_id = ?";
        String insertProductesSql = "INSERT INTO comanda_producte (comanda_id, producte_id) VALUES (?, ?)";

        try (Connection connection = dataSource.getConnection()){
            connection.setAutoCommit(false);

            try{
                try(PreparedStatement ps = connection.prepareStatement(sql,  Statement.RETURN_GENERATED_KEYS)) {
                    ps.setDate(1, Date.valueOf(comanda.getData()));
                    ps.setDouble(2, comanda.getTotal());
                    ps.setInt(3, comanda.getClient().getId());
                    ps.setInt(4, comanda.getId());
                    if(ps.executeUpdate() == 0){
                        throw new ComandaException("Error al actualizar comanda amb id: " + comanda.getId());
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            comanda.setId(keys.getInt(1));
                        }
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

            } catch (SQLException | ComandaException e) {
                connection.rollback();
                throw new ComandaException("error actualitzant la comanda amb id:  " + comanda.getId(), e);
            }

        } catch (SQLException e) { throw new ComandaException("Error al actualizar comanda", e); }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM comanda WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            if(ps.executeUpdate() == 0){
                throw new ComandaException("Error al eliminar comanda: " + id);
            }
        } catch (SQLException e) {
            throw new ComandaException("Error al eliminar comanda amb id: " + id, e);
        }
    }
}
