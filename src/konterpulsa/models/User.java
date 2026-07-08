package konterpulsa.models;

public class User {
    private int id;
    private String username;
    private String nama;
    private String password;
    private String role;
    private String status;

    public User() {}

    public User(int id, String username, String nama, String password, String role, String status) {
        this.id = id;
        this.username = username;
        this.nama = nama;
        this.password = password;
        this.role = role;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}