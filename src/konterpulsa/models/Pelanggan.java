package konterpulsa.models;

public class Pelanggan {
    private int id;
    private String nama;
    private String noHp;
    private String alamat;
    private int transaksiCount;

    public Pelanggan() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public int getTransaksiCount() { return transaksiCount; }
    public void setTransaksiCount(int transaksiCount) { this.transaksiCount = transaksiCount; }

    @Override
    public String toString() {
        return nama + " - " + noHp;
    }
}