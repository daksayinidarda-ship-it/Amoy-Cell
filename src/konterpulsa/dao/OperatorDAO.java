package konterpulsa.dao;

import konterpulsa.config.DatabaseConfig;
import konterpulsa.models.Operator;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OperatorDAO {

    public List<Operator> getAll() throws SQLException {
        List<Operator> list = new ArrayList<>();
        String sql = "SELECT o.*, (SELECT COUNT(*) FROM produks WHERE operator_id = o.id) as produk_count FROM operators o ORDER BY o.nama_operator";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapOperator(rs));
            }
        }
        return list;
    }

    public Operator getById(int id) throws SQLException {
        String sql = "SELECT * FROM operators WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapOperator(rs);
            }
        }
        return null;
    }

    public void insert(Operator operator) throws SQLException {
        String sql = "INSERT INTO operators (nama_operator, kode) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, operator.getNamaOperator());
            stmt.setString(2, operator.getKode());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) operator.setId(rs.getInt(1));
            }
        }
    }

    public void update(Operator operator) throws SQLException {
        String sql = "UPDATE operators SET nama_operator=?, kode=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, operator.getNamaOperator());
            stmt.setString(2, operator.getKode());
            stmt.setInt(3, operator.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM operators WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private Operator mapOperator(ResultSet rs) throws SQLException {
        Operator op = new Operator();
        op.setId(rs.getInt("id"));
        op.setNamaOperator(rs.getString("nama_operator"));
        op.setKode(rs.getString("kode"));
        try { op.setProdukCount(rs.getInt("produk_count")); } catch (SQLException e) {}
        return op;
    }
}