package konterpulsa.dao;

import konterpulsa.config.DatabaseConfig;
import konterpulsa.models.Transaksi;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    public List<Transaksi> getAll() throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT t.*, p.nama_produk, o.nama_operator, pl.nama as nama_pelanggan, u.nama as nama_user " +
                     "FROM transaksis t " +
                     "JOIN produks p ON t.produk_id = p.id " +
                     "JOIN operators o ON p.operator_id = o.id " +
                     "LEFT JOIN pelanggans pl ON t.pelanggan_id = pl.id " +
                     "JOIN users u ON t.user_id = u.id " +
                     "ORDER BY t.created_at DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapTransaksi(rs));
            }
        }
        return list;
    }

    public List<Transaksi> getByDateRange(LocalDate dari, LocalDate sampai) throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT t.*, p.nama_produk, o.nama_operator, pl.nama as nama_pelanggan, u.nama as nama_user " +
                     "FROM transaksis t " +
                     "JOIN produks p ON t.produk_id = p.id " +
                     "JOIN operators o ON p.operator_id = o.id " +
                     "LEFT JOIN pelanggans pl ON t.pelanggan_id = pl.id " +
                     "JOIN users u ON t.user_id = u.id " +
                     "WHERE t.tanggal BETWEEN ? AND ? " +
                     "ORDER BY t.created_at DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(dari));
            stmt.setDate(2, Date.valueOf(sampai));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTransaksi(rs));
                }
            }
        }
        return list;
    }

    public Transaksi getById(int id) throws SQLException {
        String sql = "SELECT t.*, p.nama_produk, o.nama_operator, pl.nama as nama_pelanggan, u.nama as nama_user " +
                     "FROM transaksis t " +
                     "JOIN produks p ON t.produk_id = p.id " +
                     "JOIN operators o ON p.operator_id = o.id " +
                     "LEFT JOIN pelanggans pl ON t.pelanggan_id = pl.id " +
                     "JOIN users u ON t.user_id = u.id " +
                     "WHERE t.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapTransaksi(rs);
            }
        }
        return null;
    }

    public void insert(Transaksi t) throws SQLException {
        String sql = "INSERT INTO transaksis (no_transaksi, tanggal, pelanggan_id, produk_id, harga_satuan, jumlah, total_harga, bayar, user_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, t.getNoTransaksi());
            stmt.setDate(2, Date.valueOf(t.getTanggal()));
            if (t.getPelangganId() != null) {
                stmt.setInt(3, t.getPelangganId());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.setInt(4, t.getProdukId());
            stmt.setDouble(5, t.getHargaSatuan());
            stmt.setInt(6, t.getJumlah());
            stmt.setDouble(7, t.getTotalHarga());
            stmt.setDouble(8, t.getBayar());
            stmt.setInt(9, t.getUserId());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) t.setId(rs.getInt(1));
            }
        }
    }

    public int getTodayCount() throws SQLException {
        String sql = "SELECT COUNT(*) as cnt FROM transaksis WHERE DATE(created_at) = CURDATE()";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("cnt");
        }
        return 0;
    }

    public double getTotalPenjualan(int bulan, int tahun) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_harga), 0) as total FROM transaksis WHERE MONTH(tanggal) = ? AND YEAR(tanggal) = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bulan);
            stmt.setInt(2, tahun);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("total");
            }
        }
        return 0;
    }

    public int getCountTransaksi(int bulan, int tahun) throws SQLException {
        String sql = "SELECT COUNT(*) as cnt FROM transaksis WHERE MONTH(tanggal) = ? AND YEAR(tanggal) = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bulan);
            stmt.setInt(2, tahun);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt("cnt");
            }
        }
        return 0;
    }

    public double[] getChartData(int tahun) throws SQLException {
        double[] data = new double[12];
        String sql = "SELECT MONTH(tanggal) as bulan, COALESCE(SUM(total_harga), 0) as total FROM transaksis WHERE YEAR(tanggal) = ? GROUP BY MONTH(tanggal)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, tahun);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int bulan = rs.getInt("bulan");
                    data[bulan - 1] = rs.getDouble("total");
                }
            }
        }
        return data;
    }

    public List<Transaksi> getLatest(int limit) throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT t.*, p.nama_produk, o.nama_operator, pl.nama as nama_pelanggan, u.nama as nama_user " +
                     "FROM transaksis t " +
                     "JOIN produks p ON t.produk_id = p.id " +
                     "JOIN operators o ON p.operator_id = o.id " +
                     "LEFT JOIN pelanggans pl ON t.pelanggan_id = pl.id " +
                     "JOIN users u ON t.user_id = u.id " +
                     "ORDER BY t.created_at DESC LIMIT ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTransaksi(rs));
                }
            }
        }
        return list;
    }

    public List<Transaksi> getLaporanPenjualan(LocalDate dari, LocalDate sampai) throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT DATE(tanggal) as tanggal, COUNT(*) as total_transaksi, SUM(total_harga) as total_penjualan " +
                     "FROM transaksis WHERE tanggal BETWEEN ? AND ? GROUP BY DATE(tanggal) ORDER BY tanggal";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(dari));
            stmt.setDate(2, Date.valueOf(sampai));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaksi t = new Transaksi();
                    t.setTanggal(rs.getDate("tanggal").toLocalDate());
                    t.setJumlah(rs.getInt("total_transaksi"));
                    t.setTotalHarga(rs.getDouble("total_penjualan"));
                    list.add(t);
                }
            }
        }
        return list;
    }

    private Transaksi mapTransaksi(ResultSet rs) throws SQLException {
        Transaksi t = new Transaksi();
        t.setId(rs.getInt("id"));
        t.setNoTransaksi(rs.getString("no_transaksi"));
        t.setTanggal(rs.getDate("tanggal").toLocalDate());
        t.setPelangganId(rs.getObject("pelanggan_id") != null ? rs.getInt("pelanggan_id") : null);
        t.setNamaPelanggan(rs.getString("nama_pelanggan"));
        t.setProdukId(rs.getInt("produk_id"));
        t.setNamaProduk(rs.getString("nama_produk"));
        t.setNamaOperator(rs.getString("nama_operator"));
        t.setHargaSatuan(rs.getDouble("harga_satuan"));
        t.setJumlah(rs.getInt("jumlah"));
        t.setTotalHarga(rs.getDouble("total_harga"));
        t.setBayar(rs.getDouble("bayar"));
        t.setKembalian(rs.getDouble("bayar") - rs.getDouble("total_harga"));
        t.setUserId(rs.getInt("user_id"));
        t.setNamaUser(rs.getString("nama_user"));
        return t;
    }
}