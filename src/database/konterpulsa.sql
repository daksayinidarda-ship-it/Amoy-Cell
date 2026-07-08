-- ============================================
-- DATABASE: amoycell
-- Aplikasi Amoy Cell - Java Desktop
-- ============================================

CREATE DATABASE IF NOT EXISTS konterpulsa;
USE konterpulsa;

-- ====== TABEL USERS ======
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('admin', 'kasir', 'pemilik') NOT NULL DEFAULT 'kasir',
    status ENUM('aktif', 'nonaktif') NOT NULL DEFAULT 'aktif',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====== TABEL OPERATORS ======
CREATE TABLE IF NOT EXISTS operators (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_operator VARCHAR(100) NOT NULL,
    kode VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====== TABEL PRODUKS ======
CREATE TABLE IF NOT EXISTS produks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode_produk VARCHAR(50) NOT NULL UNIQUE,
    nama_produk VARCHAR(150) NOT NULL,
    operator_id INT NOT NULL,
    harga DOUBLE NOT NULL DEFAULT 0,
    stok INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (operator_id) REFERENCES operators(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====== TABEL PELANGGANS ======
CREATE TABLE IF NOT EXISTS pelanggans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    alamat TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====== TABEL TRANSAKSIS ======
CREATE TABLE IF NOT EXISTS transaksis (
    id INT AUTO_INCREMENT PRIMARY KEY,
    no_transaksi VARCHAR(50) NOT NULL UNIQUE,
    tanggal DATE NOT NULL,
    pelanggan_id INT NULL,
    produk_id INT NOT NULL,
    harga_satuan DOUBLE NOT NULL,
    jumlah INT NOT NULL,
    total_harga DOUBLE NOT NULL,
    bayar DOUBLE NOT NULL,
    user_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (pelanggan_id) REFERENCES pelanggans(id) ON DELETE SET NULL,
    FOREIGN KEY (produk_id) REFERENCES produks(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ====== SEEDER: Data Awal ======
INSERT INTO users (username, nama, password, role, status) VALUES
('admin', 'Administrator', MD5('admin123'), 'admin', 'aktif'),
('kasir1', 'Kasir Satu', MD5('kasir123'), 'kasir', 'aktif'),
('pemilik', 'Pemilik Toko', MD5('pemilik123'), 'pemilik', 'aktif');

INSERT INTO operators (nama_operator, kode) VALUES
('Telkomsel', 'TELKOMSEL'),
('Indosat', 'INDOSAT'),
('XL Axiata', 'XL'),
('Tri', 'TRI'),
('Smartfren', 'SMARTFREN');

INSERT INTO pelanggans (nama, no_hp, alamat) VALUES
('Budi Santoso', '081234567890', 'Jl. Merdeka No. 1'),
('Siti Rahmawati', '085678901234', 'Jl. Sudirman No. 10'),
('Ahmad Hidayat', '087890123456', 'Jl. Gatot Subroto No. 5');