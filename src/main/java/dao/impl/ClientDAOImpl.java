package dao.impl;

import dao.ClientDAO;
import dao.DataSourceSingleton;
import exception.ClientException;
import model.Client;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientDAOImpl implements ClientDAO {

    private DataSource dataSource;

    public ClientDAOImpl() {
        this.dataSource = DataSourceSingleton.getDataSource();
    }

    @Override
    public void create(Client client) throws SQLException {
        String sql = "INSERT INTO client (nom, email, telefon) VALUES (?, ?, ?)";

        try (Connection con = this.dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, client.getNom());
            ps.setString(2, client.getEmail());
            ps.setString(3, client.getTelefon());

            if(ps.executeUpdate() == 0){ throw new ClientException("Error guardan el client");}
        }


    }

    @Override
    public Client find(int id) throws SQLException {
        String sql = "SELECT * FROM client WHERE id = ?";

        try(Connection con = this.dataSource.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if(!rs.next()){ throw new ClientException("No se a trobat el client");}
            return new Client(id, rs.getString("nom"),
                    rs.getString("email"),
                    rs.getString("telefon"));
        }
    }

    @Override
    public List<Client> findAll() throws SQLException {
        String sql = "SELECT * FROM client ";
        List<Client> clients = new ArrayList<>();

        try(Connection conn = this.dataSource.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)){
            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                Client client = new Client(rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("email"),
                        rs.getString("telefon"));
                clients.add(client);
            }
        }

        return clients;
    }

    @Override
    public void update(Client client) throws SQLException {
        String sql = "UPDATE client SET  nom = ?, email = ?, telefon = ? WHERE id = ?";

        try(Connection conn = this.dataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, client.getNom());
            ps.setString(2, client.getEmail());
            ps.setString(3, client.getTelefon());
            ps.setInt(4, client.getId());

            if (ps.executeUpdate() == 0){ throw new ClientException("Error actualitzan el client amb id: " + client.getId());}

        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM client WHERE id = ?";

        try(Connection conn = this.dataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, id);
            if(ps.executeUpdate() == 0){ throw new ClientException("Error eliminant el client amb id: " + id);}
        }
    }
}
