package konterpulsa.models;

public class Operator {
    private int id;
    private String namaOperator;
    private String kode;
    private int produkCount;

    public Operator() {}

    public Operator(int id, String namaOperator, String kode) {
        this.id = id;
        this.namaOperator = namaOperator;
        this.kode = kode;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNamaOperator() { return namaOperator; }
    public void setNamaOperator(String namaOperator) { this.namaOperator = namaOperator; }

    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }

    public int getProdukCount() { return produkCount; }
    public void setProdukCount(int produkCount) { this.produkCount = produkCount; }

    @Override
    public String toString() {
        return namaOperator;
    }
}