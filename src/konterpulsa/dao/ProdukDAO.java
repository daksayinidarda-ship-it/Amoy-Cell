package konterpulsa.dao;

import konterpulsa.config.DatabaseConfig;
import konterpulsa.models.Produk;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    public List<Produk> getAll() throws SQLException {
        List<Produk> list = new ArrayList<>();
        String sql = "SELECT p.*, o.nama_operator FROM produks p JOIN operators o ON p.operator_id = o.id ORDER BY p.nama_produk";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapProduk(rs));
            }
        }
        return list;
    }

    public Produk getById(int id) throws SQLException {
        String sql = "SELECT p.*, o.nama_operator FROM produks p JOIN operators o ON p.operator_id = o.id WHERE p.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapProduk(rs);
            }
        }
        return null;
    }

    public void insert(Produk produk) throws SQLException {
        String sql = "INSERT INTO produks (kode_produk, nama_produk, operator_id, harga, stok) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, produk.getKodeProduk());
            stmt.setString(2, produk.getNamaProduk());
            stmt.setInt(3, produk.getOperatorId());
            stmt.setDouble(4, produk.getHarga());
            stmt.setInt(5, produk.getStok());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) produk.setId(rs.getInt(1));
            }
        }
    }

    public void update(Produk produk) throws SQLException {
        String sql = "UPDATE produks SET kode_produk=?, nama_produk=?, operator_id=?, harga=?, stok=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, produk.getKodeProduk());
            stmt.setString(2, produk.getNamaProduk());
            stmt.setInt(3, produk.getOperatorId());
            stmt.setDouble(4, produk.getHarga());
            stmt.setInt(5, produk.getStok());
            stmt.setInt(6, produk.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM produks WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public void updateStok(int id, int tambahStok) throws SQLException {
        String sql = "UPDATE produks SET stok = stok + ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tambahStok);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }

    public void decrementStok(int id, int jumlah) throws SQLException {
        String sql = "UPDATE produks SET stok = stok - ? WHERE id = ? AND stok >= ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, jumlah);
            stmt.setInt(2, id);
            stmt.setInt(3, jumlah);
            stmt.executeUpdate();
        }
    }

    public List<Produk> getStokMenipis() throws SQLException {
        List<Produk> list = new ArrayList<>();
        String sql = "SELECT p.*, o.nama_operator FROM produks p JOIN operators o ON p.operator_id = o.id WHERE p.stok <= 5 AND p.stok > 0 ORDER BY p.stok";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapProduk(rs));
            }
        }
        return list;
    }

    private Produk mapProduk(ResultSet rs) throws SQLException {
        Produk p = new Produk();
        p.setId(rs.getInt("id"));
        p.setKodeProduk(rs.getString("kode_produk"));
        p.setNamaProduk(rs.getString("nama_produk"));
        p.setOperatorId(rs.getInt("operator_id"));
        p.setNamaOperator(rs.getString("nama_operator"));
        p.setHarga(rs.getDouble("harga"));
        p.setStok(rs.getInt("stok"));
        return p;
    }
}