package konterpulsa.models;

public class Produk {
    private int id;
    private String kodeProduk;
    private String namaProduk;
    private int operatorId;
    private String namaOperator;
    private double harga;
    private int stok;

    public Produk() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKodeProduk() { return kodeProduk; }
    public void setKodeProduk(String kodeProduk) { this.kodeProduk = kodeProduk; }

    public String getNamaProduk() { return namaProduk; }
    public void setNamaProduk(String namaProduk) { this.namaProduk = namaProduk; }

    public int getOperatorId() { return operatorId; }
    public void setOperatorId(int operatorId) { this.operatorId = operatorId; }

    public String getNamaOperator() { return namaOperator; }
    public void setNamaOperator(String namaOperator) { this.namaOperator = namaOperator; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    @Override
    public String toString() {
        return namaProduk + " - Rp" + String.format("%,.0f", harga);
    }
}