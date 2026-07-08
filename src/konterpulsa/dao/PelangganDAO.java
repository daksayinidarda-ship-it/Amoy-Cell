package konterpulsa.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import konterpulsa.config.DatabaseConfig;
import konterpulsa.models.Pelanggan;

public class PelangganDAO {

    public List<Pelanggan> getAll() throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT p.*, (SELECT COUNT(*) FROM transaksis WHERE pelanggan_id = p.id) as transaksi_count FROM pelanggans p ORDER BY p.nama";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapPelanggan(rs));
            }
        }
        return list;
    }

    public Pelanggan getById(int id) throws SQLException {
        String sql = "SELECT p.*, (SELECT COUNT(*) FROM transaksis WHERE pelanggan_id = p.id) as transaksi_count FROM pelanggans p WHERE p.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapPelanggan(rs);
            }
        }
        return null;
    }

    public void insert(Pelanggan pelanggan) throws SQLException {
        String sql = "INSERT INTO pelanggans (nama, no_hp, alamat) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, pelanggan.getNama());
            stmt.setString(2, pelanggan.getNoHp());
            stmt.setString(3, pelanggan.getAlamat());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) pelanggan.setId(rs.getInt(1));
            }
        }
    }

    public void update(Pelanggan pelanggan) throws SQLException {
        String sql = "UPDATE pelanggans SET nama=?, no_hp=?, alamat=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pelanggan.getNama());
            stmt.setString(2, pelanggan.getNoHp());
            stmt.setString(3, pelanggan.getAlamat());
            stmt.setInt(4, pelanggan.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM pelanggans WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private Pelanggan mapPelanggan(ResultSet rs) throws SQLException {
        Pelanggan p = new Pelanggan();
        p.setId(rs.getInt("id"));
        p.setNama(rs.getString("nama"));
        p.setNoHp(rs.getString("no_hp"));
        p.setAlamat(rs.getString("alamat"));
        try { p.setTransaksiCount(rs.getInt("transaksi_count")); } catch (SQLException e) {}
        return p;
    }
}