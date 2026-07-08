-- ============================================
-- SEED DATA LENGKAP - Amoy Cell
-- ============================================

USE konterpulsa;

-- ====== PRODUK PULSA & PAKET DATA ======
-- Telkomsel (id=1)
INSERT INTO produks (kode_produk, nama_produk, operator_id, harga, stok) VALUES
('TEL5', 'Pulsa Telkomsel 5.000', 1, 5500, 100),
('TEL10', 'Pulsa Telkomsel 10.000', 1, 10500, 100),
('TEL15', 'Pulsa Telkomsel 15.000', 1, 15500, 100),
('TEL20', 'Pulsa Telkomsel 20.000', 1, 20500, 100),
('TEL25', 'Pulsa Telkomsel 25.000', 1, 25500, 100),
('TEL50', 'Pulsa Telkomsel 50.000', 1, 50500, 100),
('TEL100', 'Pulsa Telkomsel 100.000', 1, 100500, 100),
('TELD1', 'Telkomsel Data 1GB', 1, 15000, 50),
('TELD3', 'Telkomsel Data 3GB', 1, 35000, 50),
('TELD5', 'Telkomsel Data 5GB', 1, 50000, 50);

-- Indosat (id=2)
INSERT INTO produks (kode_produk, nama_produk, operator_id, harga, stok) VALUES
('IND5', 'Pulsa Indosat 5.000', 2, 5200, 100),
('IND10', 'Pulsa Indosat 10.000', 2, 10200, 100),
('IND20', 'Pulsa Indosat 20.000', 2, 20200, 100),
('IND25', 'Pulsa Indosat 25.000', 2, 25200, 100),
('IND50', 'Pulsa Indosat 50.000', 2, 50200, 100),
('IND100', 'Pulsa Indosat 100.000', 2, 100200, 100),
('INDD2', 'Indosat Data 2GB', 2, 20000, 50),
('INDD5', 'Indosat Data 5GB', 2, 45000, 50);

-- XL Axiata (id=3)
INSERT INTO produks (kode_produk, nama_produk, operator_id, harga, stok) VALUES
('XL5', 'Pulsa XL 5.000', 3, 5300, 100),
('XL10', 'Pulsa XL 10.000', 3, 10300, 100),
('XL20', 'Pulsa XL 20.000', 3, 20300, 100),
('XL25', 'Pulsa XL 25.000', 3, 25300, 100),
('XL50', 'Pulsa XL 50.000', 3, 50300, 100),
('XL100', 'Pulsa XL 100.000', 3, 100300, 100),
('XLD1', 'XL Data 1GB', 3, 12000, 50),
('XLD3', 'XL Data 3GB', 3, 30000, 50);

-- Tri (id=4)
INSERT INTO produks (kode_produk, nama_produk, operator_id, harga, stok) VALUES
('TRI5', 'Pulsa Tri 5.000', 4, 5100, 100),
('TRI10', 'Pulsa Tri 10.000', 4, 10100, 100),
('TRI20', 'Pulsa Tri 20.000', 4, 20100, 100),
('TRI25', 'Pulsa Tri 25.000', 4, 25100, 100),
('TRI50', 'Pulsa Tri 50.000', 4, 50100, 100),
('TRI100', 'Pulsa Tri 100.000', 4, 100100, 100),
('TRID1', 'Tri Data 1GB', 4, 10000, 50),
('TRID3', 'Tri Data 3GB', 4, 25000, 50);

-- Smartfren (id=5)
INSERT INTO produks (kode_produk, nama_produk, operator_id, harga, stok) VALUES
('SMR5', 'Pulsa Smartfren 5.000', 5, 5400, 100),
('SMR10', 'Pulsa Smartfren 10.000', 5, 10400, 100),
('SMR20', 'Pulsa Smartfren 20.000', 5, 20400, 100),
('SMR25', 'Pulsa Smartfren 25.000', 5, 25400, 100),
('SMR50', 'Pulsa Smartfren 50.000', 5, 50400, 100),
('SMR100', 'Pulsa Smartfren 100.000', 5, 100400, 100),
('SMRD2', 'Smartfren Data 2GB', 5, 22000, 50),
('SMRD5', 'Smartfren Data 5GB', 5, 48000, 50);

-- ====== PELANGGAN TAMBAHAN ======
INSERT INTO pelanggans (nama, no_hp, alamat) VALUES
('Dewi Lestari', '082345678901', 'Jl. Diponegoro No. 15'),
('Rudi Hartono', '083456789012', 'Jl. Ahmad Yani No. 22'),
('Fitriani', '084567890123', 'Jl. Pahlawan No. 8'),
('Hendra Gunawan', '085678901235', 'Jl. Merpati No. 3'),
('Rina Marlina', '086789012345', 'Jl. Kenanga No. 12'),
('Agus Wijaya', '087890123457', 'Jl. Mawar No. 7'),
('Sari Dewi', '088901234567', 'Jl. Melati No. 5'),
('Bambang Suprapto', '089012345678', 'Jl. Anggrek No. 9'),
('Tuti Alawiyah', '081112223334', 'Jl. Flamboyan No. 2'),
('Eko Prasetyo', '082223334445', 'Jl. Cempaka No. 11');

-- ====== TRANSAKSI CONTOH ======
-- Transaksi menggunakan produk yang sudah ada (produk_id 1-42)
-- Produk: TEL5(id=1), TEL10(id=2), TEL20(id=4), TEL50(id=6), TEL100(id=7)
-- Produk: IND10(id=12), IND20(id=13), IND50(id=15)
-- Produk: XL10(id=19), XL20(id=20), XL50(id=22)
-- Produk: TRI10(id=26), TRI20(id=27), TRI50(id=29)
-- Produk: SMR10(id=33), SMR20(id=34), SMR50(id=36)

INSERT INTO transaksis (no_transaksi, tanggal, pelanggan_id, produk_id, harga_satuan, jumlah, total_harga, bayar, user_id) VALUES
('TRX-20260701-001', '2026-07-01', 1, 2, 10500, 2, 21000, 21000, 1),
('TRX-20260701-002', '2026-07-01', 3, 6, 50500, 1, 50500, 51000, 1),
('TRX-20260701-003', '2026-07-01', 5, 12, 10200, 3, 30600, 31000, 2),
('TRX-20260702-001', '2026-07-02', 2, 4, 20500, 1, 20500, 21000, 1),
('TRX-20260702-002', '2026-07-02', 7, 19, 10300, 2, 20600, 21000, 2),
('TRX-20260702-003', '2026-07-02', 9, 26, 10100, 1, 10100, 11000, 1),
('TRX-20260703-001', '2026-07-03', 4, 7, 100500, 1, 100500, 101000, 1),
('TRX-20260703-002', '2026-07-03', 6, 15, 50200, 2, 100400, 101000, 2),
('TRX-20260703-003', '2026-07-03', 8, 22, 50300, 1, 50300, 51000, 1),
('TRX-20260703-004', '2026-07-03', 10, 33, 10400, 1, 10400, 11000, 2),
('TRX-20260704-001', '2026-07-04', 1, 1, 5500, 5, 27500, 28000, 1),
('TRX-20260704-002', '2026-07-04', 3, 20, 20300, 1, 20300, 21000, 2),
('TRX-20260704-003', '2026-07-04', 5, 27, 20100, 2, 40200, 41000, 1),
('TRX-20260705-001', '2026-07-05', 2, 6, 50500, 1, 50500, 51000, 1),
('TRX-20260705-002', '2026-07-05', 7, 34, 20400, 1, 20400, 21000, 2),
('TRX-20260705-003', '2026-07-05', 4, 13, 20200, 3, 60600, 61000, 1),
('TRX-20260705-004', '2026-07-05', 9, 36, 50400, 1, 50400, 51000, 2),
('TRX-20260705-005', '2026-07-05', 6, 2, 10500, 2, 21000, 21000, 1);