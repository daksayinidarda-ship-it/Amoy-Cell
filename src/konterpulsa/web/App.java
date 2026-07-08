package konterpulsa.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.*;
import konterpulsa.dao.*;
import konterpulsa.models.*;

public class App {
    private static UserDAO userDAO = new UserDAO();
    private static PelangganDAO pelangganDAO = new PelangganDAO();
    private static ProdukDAO produkDAO = new ProdukDAO();
    private static OperatorDAO operatorDAO = new OperatorDAO();
    private static TransaksiDAO transaksiDAO = new TransaksiDAO();

    private static final String CSS = "" +
        "<style>" +
        "*{margin:0;padding:0;box-sizing:border-box}" +
        "body{font-family:'Segoe UI',system-ui,-apple-system,sans-serif;background:#f0f2f5;color:#1a202c;font-size:15px;line-height:1.6}" +
        ".navbar{background:linear-gradient(135deg,#667eea 0%,#764ba2 100%)!important;padding:14px 0;box-shadow:0 2px 20px rgba(102,126,234,0.3)}" +
        ".navbar-brand{font-weight:700;font-size:1.3rem;letter-spacing:-0.5px;color:#fff!important}" +
        ".navbar .nav-link{font-weight:500;padding:8px 16px!important;border-radius:8px;transition:all 0.3s;margin:0 2px;color:rgba(255,255,255,0.9)!important;font-size:0.9rem}" +
        ".navbar .nav-link:hover{background:rgba(255,255,255,0.15);color:#fff!important}" +
        ".navbar .nav-link.active{background:rgba(255,255,255,0.2);color:#fff!important}" +
        ".navbar-text{font-weight:500;color:#fff!important;font-size:0.9rem}" +
        ".btn-logout{background:rgba(255,255,255,0.15);border:2px solid rgba(255,255,255,0.3);color:#fff!important;border-radius:8px;padding:6px 18px!important;font-weight:600;transition:all 0.3s;font-size:0.85rem}" +
        ".btn-logout:hover{background:rgba(255,255,255,0.25);border-color:rgba(255,255,255,0.5);color:#fff!important}" +
        ".page-title{font-size:1.6rem;font-weight:700;color:#1a202c;margin-bottom:24px;padding-bottom:12px;border-bottom:3px solid #667eea;display:inline-block}" +
        ".card-modern{background:#fff;border:none;border-radius:16px;box-shadow:0 2px 12px rgba(0,0,0,0.06);transition:all 0.3s;overflow:hidden}" +
        ".card-modern:hover{box-shadow:0 8px 30px rgba(0,0,0,0.1)}" +
        ".card-modern .card-body{padding:24px}" +
        ".stat-card{position:relative;overflow:hidden;text-shadow:0 1px 3px rgba(0,0,0,0.2)}" +
        ".stat-card .stat-icon{font-size:2.5rem;opacity:0.15;position:absolute;right:20px;top:20px}" +
        ".stat-card h5{font-size:0.85rem;text-transform:uppercase;letter-spacing:1px;opacity:0.95;margin-bottom:8px;font-weight:600}" +
        ".stat-card h3{font-size:1.8rem;font-weight:800;color:#fff}" +
        ".stat-card .stat-footer{font-size:0.8rem;opacity:0.9;margin-top:8px;color:#fff}" +
        ".table-modern{width:100%;border-collapse:separate;border-spacing:0;background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 2px 12px rgba(0,0,0,0.06)}" +
        ".table-modern thead th{background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;font-weight:600;font-size:0.8rem;text-transform:uppercase;letter-spacing:0.5px;padding:14px 16px;border:none}" +
        ".table-modern tbody td{padding:12px 16px;border-bottom:1px solid #e2e8f0;vertical-align:middle;font-size:0.88rem;color:#2d3748}" +
        ".table-modern tbody tr:last-child td{border-bottom:none}" +
        ".table-modern tbody tr:hover{background:#ebf4ff}" +
        ".table-modern tbody tr{transition:background 0.2s}" +
        ".btn-action{width:34px;height:34px;padding:0!important;display:inline-flex;align-items:center;justify-content:center;border-radius:8px!important;font-size:0.85rem;transition:all 0.2s}" +
        ".btn-action:hover{transform:translateY(-2px);box-shadow:0 4px 12px rgba(0,0,0,0.15)}" +
        ".btn-primary-modern{background:linear-gradient(135deg,#667eea,#764ba2);border:none;border-radius:10px;padding:10px 24px;font-weight:600;transition:all 0.3s;color:#fff;font-size:0.9rem}" +
        ".btn-primary-modern:hover{transform:translateY(-2px);box-shadow:0 6px 20px rgba(102,126,234,0.4);color:#fff}" +
        ".btn-success-modern{background:linear-gradient(135deg,#48bb78,#38a169);border:none;border-radius:10px;padding:10px 24px;font-weight:600;transition:all 0.3s;color:#fff;font-size:0.9rem}" +
        ".btn-success-modern:hover{transform:translateY(-2px);box-shadow:0 6px 20px rgba(72,187,120,0.4);color:#fff}" +
        ".btn-danger-modern{background:linear-gradient(135deg,#fc8181,#e53e3e);border:none;border-radius:10px;padding:10px 24px;font-weight:600;transition:all 0.3s;color:#fff;font-size:0.9rem}" +
        ".btn-danger-modern:hover{transform:translateY(-2px);box-shadow:0 6px 20px rgba(252,129,129,0.4);color:#fff}" +
        ".btn-warning-modern{background:linear-gradient(135deg,#f6ad55,#dd6b20);border:none;border-radius:10px;padding:10px 24px;font-weight:600;transition:all 0.3s;color:#fff;font-size:0.9rem}" +
        ".btn-warning-modern:hover{transform:translateY(-2px);box-shadow:0 6px 20px rgba(246,173,85,0.4);color:#fff}" +
        ".btn-secondary-modern{background:linear-gradient(135deg,#a0aec0,#718096);border:none;border-radius:10px;padding:10px 24px;font-weight:600;transition:all 0.3s;color:#fff;font-size:0.9rem}" +
        ".btn-secondary-modern:hover{transform:translateY(-2px);box-shadow:0 6px 20px rgba(160,174,192,0.4);color:#fff}" +
        ".btn-info-modern{background:linear-gradient(135deg,#4299e1,#3182ce);border:none;border-radius:8px;padding:10px 24px;font-weight:600;transition:all 0.3s;color:#fff;font-size:0.9rem}" +
        ".btn-info-modern:hover{transform:translateY(-2px);box-shadow:0 6px 20px rgba(66,153,225,0.4);color:#fff}" +
        ".form-modern .form-label{font-weight:600;font-size:0.88rem;color:#2d3748;margin-bottom:6px}" +
        ".form-modern .form-control,.form-modern .form-select{border:2px solid #e2e8f0;border-radius:10px;padding:10px 14px;font-size:0.9rem;transition:all 0.3s;color:#1a202c}" +
        ".form-modern .form-control:focus,.form-modern .form-select:focus{border-color:#667eea;box-shadow:0 0 0 3px rgba(102,126,234,0.15);outline:none}" +
        ".form-modern textarea.form-control{min-height:100px}" +
        ".form-modern .form-control::placeholder{color:#a0aec0}" +
        ".alert-modern{border:none;border-radius:12px;padding:16px 20px;font-weight:500;font-size:0.9rem}" +
        ".alert-modern.alert-danger{background:#fff5f5;color:#c53030;border-left:4px solid #fc8181}" +
        ".alert-modern.alert-success{background:#f0fff4;color:#276749;border-left:4px solid #48bb78}" +
        ".login-page{min-height:100vh;display:flex;align-items:center;justify-content:center;background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);position:relative;overflow:hidden}" +
        ".login-card{background:#fff;border-radius:24px;padding:40px;box-shadow:0 20px 60px rgba(0,0,0,0.3);width:100%;max-width:420px;position:relative;z-index:1}" +
        ".login-card .logo{width:70px;height:70px;background:linear-gradient(135deg,#667eea,#764ba2);border-radius:20px;display:flex;align-items:center;justify-content:center;margin:0 auto 20px;font-size:2rem;color:#fff;box-shadow:0 8px 25px rgba(102,126,234,0.3)}" +
        ".login-card h3{font-weight:800;color:#1a202c;margin-bottom:4px;font-size:1.5rem}" +
        ".login-card p{color:#718096;font-size:0.9rem;margin-bottom:24px}" +
        ".login-card .form-label{font-weight:600;font-size:0.88rem;color:#2d3748;margin-bottom:6px}" +
        ".login-card .form-control{background:#f7fafc;border:2px solid #e2e8f0;border-radius:12px;padding:12px 16px;font-size:0.95rem;transition:all 0.3s;color:#1a202c}" +
        ".login-card .form-control:focus{background:#fff;border-color:#667eea;box-shadow:0 0 0 3px rgba(102,126,234,0.15)}" +
        ".login-card .btn-login{background:linear-gradient(135deg,#667eea,#764ba2);border:none;border-radius:12px;padding:12px;font-weight:700;font-size:1rem;transition:all 0.3s;color:#fff;width:100%}" +
        ".login-card .btn-login:hover{transform:translateY(-2px);box-shadow:0 8px 25px rgba(102,126,234,0.4)}" +
        ".login-card .input-group-text{background:#f7fafc;border:2px solid #e2e8f0;border-right:none;border-radius:12px 0 0 12px;color:#718096;font-size:1rem}" +
        ".login-card .input-group .form-control{border-left:none;border-radius:0 12px 12px 0}" +
        ".content-wrapper{min-height:calc(100vh - 76px);padding:30px 0}" +
        ".footer-text{text-align:center;padding:20px;color:#a0aec0;font-size:0.85rem}" +
        ".badge-status{padding:4px 14px;border-radius:20px;font-size:0.8rem;font-weight:600;display:inline-block}" +
        ".badge-aktif{background:#c6f6d5;color:#22543d}" +
        ".badge-nonaktif{background:#fed7d7;color:#9b2c2c}" +
        ".badge-role{background:#e9d8fd;color:#553c9a;padding:4px 14px;border-radius:20px;font-size:0.8rem;font-weight:600;display:inline-block}" +
        ".stok-habis{background:#fff5f5!important}" +
        ".stok-habis td{color:#c53030!important;font-weight:600}" +
        ".stok-menipis{background:#fffff0!important}" +
        ".stok-menipis td{color:#975a16!important;font-weight:600}" +
        "code{background:#edf2f7;padding:2px 8px;border-radius:4px;font-size:0.85rem;color:#2d3748}" +
        "strong{color:#1a202c}" +
        ".text-muted{color:#718096!important}" +
        ".text-primary{color:#667eea!important}" +
        ".text-success{color:#48bb78!important}" +
        ".text-warning{color:#ecc94b!important}" +
        ".text-danger{color:#fc8181!important}" +
        "@keyframes fadeIn{from{opacity:0;transform:translateY(20px)}to{opacity:1;transform:translateY(0)}}" +
        ".fade-in{animation:fadeIn 0.5s ease-out}" +
        "@keyframes slideUp{from{opacity:0;transform:translateY(30px)}to{opacity:1;transform:translateY(0)}}" +
        ".slide-up{animation:slideUp 0.6s ease-out}" +
        ".card-header-modern{background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;padding:16px 24px;font-weight:600;font-size:1rem}" +
        ".empty-state{text-align:center;padding:60px 20px;color:#a0aec0}" +
        ".empty-state i{font-size:4rem;margin-bottom:16px;opacity:0.5}" +
        ".empty-state h5{color:#718096;font-weight:600;font-size:1.1rem}" +
        ".empty-state p{color:#a0aec0;font-size:0.9rem}" +
        "@media(max-width:768px){.stat-card h3{font-size:1.4rem}.navbar-brand{font-size:1.1rem}.login-card{padding:24px;margin:16px}.table-modern{font-size:0.8rem}}" +
        "</style>";

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        server.createContext("/", new StaticHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/logout", new LogoutHandler());
        server.createContext("/dashboard", new DashboardHandler());
        server.createContext("/pelanggan", new PelangganHandler());
        server.createContext("/produk", new ProdukHandler());
        server.createContext("/operator", new OperatorHandler());
        server.createContext("/user", new UserHandler());
        server.createContext("/transaksi", new TransaksiHandler());
        server.createContext("/laporan", new LaporanHandler());
        server.createContext("/api", new ApiHandler());
        server.createContext("/static", new StaticFileHandler());
        server.createContext("/struk", new StrukHandler());
        server.createContext("/stok", new StokHandler());
        
        server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("========================================");
        System.out.println("  Amoy Cell Web App");
        System.out.println("  http://localhost:8080");
        System.out.println("========================================");
        System.out.println("  Login:");
        System.out.println("  Admin   : admin / admin123");
        System.out.println("  Kasir   : kasir1 / kasir123");
        System.out.println("  Pemilik : pemilik / pemilik123");
        System.out.println("========================================");
    }

    static String getSessionToken(HttpExchange exchange) {
        String cookie = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookie != null) {
            for (String c : cookie.split(";")) {
                c = c.trim();
                if (c.startsWith("session=")) return c.substring(8);
            }
        }
        return null;
    }

    static void setSessionCookie(HttpExchange exchange, String token) {
        exchange.getResponseHeaders().add("Set-Cookie", "session=" + token + "; Path=/; HttpOnly");
    }

    static String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = is.read(buf)) != -1) baos.write(buf, 0, n);
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }

    static void sendResponse(HttpExchange exchange, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    static void redirect(HttpExchange exchange, String path) throws IOException {
        exchange.getResponseHeaders().set("Location", path);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    static User authenticate(HttpExchange exchange) throws IOException {
        String token = getSessionToken(exchange);
        User user = SessionManager.getUser(token);
        if (user == null) redirect(exchange, "/login");
        return user;
    }

    // ==================== LOGIN ====================
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String token = getSessionToken(exchange);
                if (token != null && SessionManager.getUser(token) != null) {
                    redirect(exchange, "/dashboard");
                    return;
                }
                sendResponse(exchange, 200, loginPage(""));
            } else if ("POST".equals(exchange.getRequestMethod())) {
                Map<String, String> params = parseForm(readBody(exchange));
                String username = params.getOrDefault("username", "");
                String password = params.getOrDefault("password", "");
                try {
                    User user = userDAO.login(username, password);
                    if (user != null) {
                        String token = SessionManager.createSession(user);
                        setSessionCookie(exchange, token);
                        redirect(exchange, "/dashboard");
                    } else {
                        sendResponse(exchange, 200, loginPage(
                            "<div class='alert alert-modern alert-danger'><i class='bi bi-exclamation-circle me-2'></i>Username atau password salah!</div>"));
                    }
                } catch (SQLException e) {
                    sendResponse(exchange, 200, loginPage(
                        "<div class='alert alert-modern alert-danger'><i class='bi bi-exclamation-circle me-2'></i>Error: " + e.getMessage() + "</div>"));
                }
            }
        }

        private String loginPage(String msg) {
            return "<!DOCTYPE html><html lang='id'><head><meta charset='UTF-8'>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "<title>Login - Amoy Cell</title>" +
                "<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css' rel='stylesheet'>" +
                "<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css'>" +
                CSS +
                "</head><body>" +
                "<div class='login-page'>" +
                "<div class='login-card slide-up'>" +
                "<div class='logo'><i class='bi bi-phone'></i></div>" +
                "<h3 class='text-center'>Amoy Cell</h3>" +
                "<p class='text-center'>Aplikasi Penjualan Pulsa</p>" +
                msg +
                "<form method='POST' action='/login'>" +
                "<div class='mb-3'>" +
                "<label class='form-label fw-semibold'>Username</label>" +
                "<div class='input-group'>" +
                "<span class='input-group-text'><i class='bi bi-person'></i></span>" +
                "<input type='text' name='username' class='form-control' placeholder='Masukkan username' required>" +
                "</div></div>" +
                "<div class='mb-4'>" +
                "<label class='form-label fw-semibold'>Password</label>" +
                "<div class='input-group'>" +
                "<span class='input-group-text'><i class='bi bi-lock'></i></span>" +
                "<input type='password' name='password' class='form-control' placeholder='Masukkan password' required>" +
                "</div></div>" +
                "<button type='submit' class='btn btn-login'><i class='bi bi-box-arrow-in-right me-2'></i>Masuk</button>" +
                "</form></div></div></body></html>";
        }
    }

    // ==================== LOGOUT ====================
    static class LogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            SessionManager.removeSession(getSessionToken(exchange));
            redirect(exchange, "/login");
        }
    }

    // ==================== DASHBOARD ====================
    static class DashboardHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = authenticate(exchange);
            if (user == null) return;
            try {
                List<Pelanggan> pelangganList = pelangganDAO.getAll();
                List<Produk> produkList = produkDAO.getAll();
                List<Operator> operatorList = operatorDAO.getAll();
                List<Transaksi> transaksiList = transaksiDAO.getAll();
                double totalPenjualan = 0;
                for (Transaksi t : transaksiList) totalPenjualan += t.getTotalHarga();
                
                List<Transaksi> recentTrans = new ArrayList<>();
                int start = Math.max(0, transaksiList.size() - 5);
                for (int i = transaksiList.size() - 1; i >= start; i--) recentTrans.add(transaksiList.get(i));

                StringBuilder sb = new StringBuilder();
                sb.append("<div class='content-wrapper'><div class='container'>");
                sb.append("<h2 class='page-title fade-in'><i class='bi bi-speedometer2 me-2'></i>Dashboard</h2>");
                sb.append("<div class='row mb-4'>");
                sb.append(statCard("#667eea", "bi-people", "Pelanggan", String.valueOf(pelangganList.size()), "Total pelanggan terdaftar"));
                sb.append(statCard("#48bb78", "bi-box", "Produk", String.valueOf(produkList.size()), "Total produk tersedia"));
                sb.append(statCard("#4299e1", "bi-hdd-stack", "Operator", String.valueOf(operatorList.size()), "Total operator"));
                sb.append(statCard("#f6ad55", "bi-cash-stack", "Penjualan", "Rp " + fmt(totalPenjualan), "Total seluruh transaksi"));
                sb.append("</div>");
                
                // ===== GRAFIK =====
                // Grafik Penjualan Bulanan
                java.util.Map<String, Double> monthlySales = new java.util.HashMap<>();
                String[] monthNames = {"Jan","Feb","Mar","Apr","Mei","Jun","Jul","Agu","Sep","Okt","Nov","Des"};
                for (int m = 1; m <= 12; m++) monthlySales.put(String.format("%02d", m), 0.0);
                for (Transaksi t : transaksiList) {
                    if (t.getTanggal() != null) {
                        String tglStr = t.getTanggal().toString();
                        if (tglStr.length() >= 7) {
                            String month = tglStr.substring(5, 7);
                            monthlySales.merge(month, t.getTotalHarga(), Double::sum);
                        }
                    }
                }
                StringBuilder sbLabels = new StringBuilder();
                StringBuilder sbData = new StringBuilder();
                for (int m = 1; m <= 12; m++) {
                    String key = String.format("%02d", m);
                    if (m > 1) { sbLabels.append(","); sbData.append(","); }
                    sbLabels.append("'").append(monthNames[m-1]).append("'");
                    sbData.append(monthlySales.get(key));
                }
                
                // Grafik Distribusi per Operator
                java.util.Map<String, Double> operatorSales = new java.util.HashMap<>();
                java.util.Map<Integer, String> operatorNames = new java.util.HashMap<>();
                for (Operator op : operatorList) operatorNames.put(op.getId(), op.getNamaOperator());
                for (Transaksi t : transaksiList) {
                    String opName = "Lainnya";
                    for (Produk p : produkList) {
                        if (p.getId() == t.getProdukId()) {
                            opName = operatorNames.getOrDefault(p.getOperatorId(), "Lainnya");
                            break;
                        }
                    }
                    operatorSales.merge(opName, t.getTotalHarga(), Double::sum);
                }
                StringBuilder sbOpLabels = new StringBuilder();
                StringBuilder sbOpData = new StringBuilder();
                StringBuilder sbOpColors = new StringBuilder();
                String[] colors = {"#667eea","#48bb78","#f6ad55","#fc8181","#4299e1","#9f7aea"};
                int ci = 0;
                for (java.util.Map.Entry<String, Double> e : operatorSales.entrySet()) {
                    if (sbOpLabels.length() > 0) { sbOpLabels.append(","); sbOpData.append(","); sbOpColors.append(","); }
                    sbOpLabels.append("'").append(e.getKey()).append("'");
                    sbOpData.append(String.format("%.0f", e.getValue()));
                    sbOpColors.append("'").append(colors[ci % colors.length]).append("'");
                    ci++;
                }
                
                sb.append("<div class='row mb-4'>");
                sb.append("<div class='col-md-7 mb-4'><div class='card-modern'><div class='card-body'>");
                sb.append("<h5 class='fw-bold mb-3'><i class='bi bi-graph-up me-2 text-primary'></i>Penjualan Bulanan</h5>");
                sb.append("<canvas id='salesChart' height='200'></canvas>");
                sb.append("</div></div></div>");
                sb.append("<div class='col-md-5 mb-4'><div class='card-modern'><div class='card-body'>");
                sb.append("<h5 class='fw-bold mb-3'><i class='bi bi-pie-chart me-2 text-info'></i>Penjualan per Operator</h5>");
                sb.append("<canvas id='operatorChart' height='200'></canvas>");
                sb.append("</div></div></div></div>");
                
                sb.append("<script src='https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js'></script>");
                sb.append("<script>");
                sb.append("new Chart(document.getElementById('salesChart'),{type:'bar',data:{labels:[").append(sbLabels).append("],datasets:[{label:'Penjualan (Rp)',data:[").append(sbData).append("],backgroundColor:'rgba(102,126,234,0.7)',borderColor:'#667eea',borderWidth:2,borderRadius:6}]},");
                sb.append("options:{responsive:true,plugins:{legend:{display:false}},scales:{y:{beginAtZero:true,ticks:{callback:function(v){return'Rp '+v.toLocaleString('id-ID')}}}}}});");
                sb.append("new Chart(document.getElementById('operatorChart'),{type:'doughnut',data:{labels:[").append(sbOpLabels).append("],datasets:[{data:[").append(sbOpData).append("],backgroundColor:[").append(sbOpColors).append("],borderWidth:3,borderColor:'#fff'}]},");
                sb.append("options:{responsive:true,plugins:{legend:{position:'bottom',labels:{padding:15,font:{size:12}}}}}});");
                sb.append("</script>");
                
                sb.append("<div class='row mb-4'>");
                sb.append("<div class='col-md-8 mb-4'><div class='card-modern'><div class='card-body'>");
                sb.append("<h5 class='fw-bold mb-3'><i class='bi bi-clock-history me-2'></i>Transaksi Terbaru</h5>");
                if (recentTrans.isEmpty()) {
                    sb.append("<div class='empty-state'><i class='bi bi-inbox'></i><h5>Belum ada transaksi</h5><p>Mulai transaksi penjualan pertama Anda</p></div>");
                } else {
                    sb.append("<div class='table-responsive'><table class='table-modern'>");
                    sb.append("<thead><tr><th>ID</th><th>Pelanggan</th><th>Produk</th><th>Jumlah</th><th>Total</th><th>Tanggal</th></tr></thead><tbody>");
                    for (Transaksi t : recentTrans) {
                        sb.append("<tr><td><span class='badge bg-secondary'>#").append(t.getId()).append("</span></td>")
                            .append("<td><i class='bi bi-person-circle me-1 text-primary'></i>").append(nvl(t.getNamaPelanggan())).append("</td>")
                            .append("<td><i class='bi bi-phone me-1 text-success'></i>").append(nvl(t.getNamaProduk())).append("</td>")
                            .append("<td><span class='badge bg-light text-dark'>").append(t.getJumlah()).append("</span></td>")
                            .append("<td><strong>Rp ").append(fmt(t.getTotalHarga())).append("</strong></td>")
                            .append("<td><small class='text-muted'><i class='bi bi-calendar3 me-1'></i>").append(nvl(t.getTanggal())).append("</small></td></tr>");
                    }
                    sb.append("</tbody></table></div>");
                }
                sb.append("</div></div></div>");
                sb.append("<div class='col-md-4 mb-4'><div class='card-modern'><div class='card-body'>");
                sb.append("<h5 class='fw-bold mb-3'><i class='bi bi-exclamation-triangle me-2 text-warning'></i>Stok Menipis</h5>");
                boolean adaStokMenipis = false;
                for (Produk p : produkList) {
                    if (p.getStok() <= 5) {
                        adaStokMenipis = true;
                        sb.append("<div class='d-flex align-items-center mb-3 p-2 rounded bg-light'>")
                            .append("<div class='flex-shrink-0 me-3'><i class='bi bi-phone fs-4 text-warning'></i></div>")
                            .append("<div><strong>").append(p.getNamaProduk()).append("</strong><br>")
                            .append("<small class='text-muted'>Stok: ").append(p.getStok()).append("</small></div>")
                            .append("<div class='ms-auto'><span class='badge bg-danger'>").append(p.getStok() <= 0 ? "Habis" : "Menipis").append("</span></div>")
                            .append("</div>");
                    }
                }
                if (!adaStokMenipis) {
                    sb.append("<div class='empty-state'><i class='bi bi-check-circle text-success'></i><h5>Stok aman</h5><p>Semua produk tersedia</p></div>");
                }
                sb.append("</div></div></div></div>");
                sb.append("</div></div>");
                sendResponse(exchange, 200, wrap("Dashboard", sb.toString(), user));
            } catch (SQLException e) {
                sendResponse(exchange, 500, "Database error: " + e.getMessage());
            }
        }

        private String statCard(String color, String icon, String title, String value, String footer) {
            return "<div class='col-md-3 mb-3 fade-in'><div class='card-modern stat-card' style='background:linear-gradient(135deg," + color + "dd," + color + ");color:#fff'>" +
                "<div class='card-body'><i class='bi " + icon + " stat-icon'></i>" +
                "<h5>" + title + "</h5><h3>" + value + "</h3>" +
                "<div class='stat-footer'><i class='bi bi-arrow-up me-1'></i>" + footer + "</div>" +
                "</div></div></div>";
        }
    }

    // ==================== PELANGGAN ====================
    static class PelangganHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = authenticate(exchange);
            if (user == null) return;
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String query = exchange.getRequestURI().getQuery();
            try {
                if ("GET".equals(method)) {
                    if (path.contains("/form") || path.contains("/edit")) {
                        Pelanggan p = null;
                        if (query != null && query.startsWith("id=")) p = pelangganDAO.getById(Integer.parseInt(query.substring(3)));
                        showForm(exchange, user, p);
                    } else if (path.contains("/hapus") && query != null && query.startsWith("id=")) {
                        pelangganDAO.delete(Integer.parseInt(query.substring(3)));
                        redirect(exchange, "/pelanggan");
                    } else {
                        list(exchange, user);
                    }
                } else if ("POST".equals(method)) {
                    Map<String, String> params = parseForm(readBody(exchange));
                    String id = params.get("id");
                    Pelanggan p = new Pelanggan();
                    p.setNama(params.get("nama"));
                    p.setNoHp(params.get("no_hp"));
                    p.setAlamat(params.get("alamat"));
                    if (id != null && !id.isEmpty()) { p.setId(Integer.parseInt(id)); pelangganDAO.update(p); }
                    else { pelangganDAO.insert(p); }
                    redirect(exchange, "/pelanggan");
                }
            } catch (SQLException e) { sendResponse(exchange, 500, "Error: " + e.getMessage()); }
        }

        private void list(HttpExchange exchange, User user) throws IOException, SQLException {
            List<Pelanggan> list = pelangganDAO.getAll();
            StringBuilder sb = new StringBuilder();
            sb.append("<div class='content-wrapper'><div class='container'>");
            sb.append("<div class='d-flex justify-content-between align-items-center mb-4'>");
            sb.append("<h2 class='page-title mb-0'><i class='bi bi-people me-2'></i>Data Pelanggan</h2>");
            sb.append("<a href='/pelanggan/form' class='btn btn-primary-modern'><i class='bi bi-plus-circle me-1'></i>Tambah Pelanggan</a>");
            sb.append("</div>");
            if (list.isEmpty()) {
                sb.append("<div class='card-modern'><div class='card-body'><div class='empty-state'>");
                sb.append("<i class='bi bi-people'></i><h5>Belum ada pelanggan</h5><p>Tambahkan pelanggan baru untuk memulai</p>");
                sb.append("<a href='/pelanggan/form' class='btn btn-primary-modern mt-3'><i class='bi bi-plus-circle me-1'></i>Tambah Pelanggan</a>");
                sb.append("</div></div></div>");
            } else {
                sb.append("<div class='card-modern'><div class='card-body p-0'><div class='table-responsive'>");
                sb.append("<table class='table-modern mb-0'><thead><tr><th>ID</th><th>Nama</th><th>No HP</th><th>Alamat</th><th class='text-center'>Aksi</th></tr></thead><tbody>");
                for (Pelanggan p : list) {
                    sb.append("<tr><td><span class='badge bg-secondary'>#").append(p.getId()).append("</span></td>")
                        .append("<td><strong>").append(p.getNama()).append("</strong></td>")
                        .append("<td><i class='bi bi-telephone me-1 text-primary'></i>").append(p.getNoHp()).append("</td>")
                        .append("<td>").append(nvl(p.getAlamat())).append("</td>")
                        .append("<td class='text-center'>")
                        .append("<a href='/pelanggan/edit?id=").append(p.getId()).append("' class='btn btn-warning-modern btn-action me-1' title='Edit'><i class='bi bi-pencil'></i></a>")
                        .append("<a href='/pelanggan/hapus?id=").append(p.getId()).append("' class='btn btn-danger-modern btn-action' title='Hapus' onclick='return confirm(\"Yakin ingin menghapus pelanggan ini?\")'><i class='bi bi-trash'></i></a>")
                        .append("</td></tr>");
                }
                sb.append("</tbody></table></div></div></div>");
            }
            sb.append("</div></div>");
            sendResponse(exchange, 200, wrap("Pelanggan", sb.toString(), user));
        }

        private void showForm(HttpExchange exchange, User user, Pelanggan p) throws IOException {
            boolean edit = p != null;
            StringBuilder sb = new StringBuilder();
            sb.append("<div class='content-wrapper'><div class='container'>");
            sb.append("<h2 class='page-title'><i class='bi ").append(edit ? "bi-pencil" : "bi-plus-circle").append(" me-2'></i>").append(edit ? "Edit" : "Tambah").append(" Pelanggan</h2>");
            sb.append("<div class='row'><div class='col-md-6'><div class='card-modern'><div class='card-body'>");
            sb.append("<form method='POST' action='/pelanggan' class='form-modern'>");
            if (edit) sb.append("<input type='hidden' name='id' value='").append(p.getId()).append("'>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-person me-1'></i>Nama Lengkap</label>")
                .append("<input type='text' name='nama' class='form-control' value='").append(edit ? esc(p.getNama()) : "").append("' placeholder='Masukkan nama pelanggan' required></div>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-telephone me-1'></i>No. Handphone</label>")
                .append("<input type='text' name='no_hp' class='form-control' value='").append(edit ? esc(p.getNoHp()) : "").append("' placeholder='Contoh: 08123456789' required></div>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-geo-alt me-1'></i>Alamat</label>")
                .append("<textarea name='alamat' class='form-control' rows='3' placeholder='Masukkan alamat (opsional)'>").append(edit && p.getAlamat() != null ? esc(p.getAlamat()) : "").append("</textarea></div>");
            sb.append("<div class='d-flex gap-2'>");
            sb.append("<button type='submit' class='btn btn-primary-modern'><i class='bi bi-check-lg me-1'></i>Simpan</button>");
            sb.append("<a href='/pelanggan' class='btn btn-secondary-modern'><i class='bi bi-arrow-left me-1'></i>Kembali</a>");
            sb.append("</div></form></div></div></div></div>");
            sb.append("</div></div>");
            sendResponse(exchange, 200, wrap("Form Pelanggan", sb.toString(), user));
        }
    }

    // ==================== PRODUK ====================
    static class ProdukHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = authenticate(exchange);
            if (user == null) return;
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String query = exchange.getRequestURI().getQuery();
            try {
                if ("GET".equals(method)) {
                    if (path.contains("/form") || path.contains("/edit")) {
                        Produk p = null;
                        if (query != null && query.startsWith("id=")) p = produkDAO.getById(Integer.parseInt(query.substring(3)));
                        showForm(exchange, user, p);
                    } else if (path.contains("/hapus") && query != null && query.startsWith("id=")) {
                        produkDAO.delete(Integer.parseInt(query.substring(3)));
                        redirect(exchange, "/produk");
                    } else {
                        list(exchange, user);
                    }
                } else if ("POST".equals(method)) {
                    Map<String, String> params = parseForm(readBody(exchange));
                    String id = params.get("id");
                    Produk p = new Produk();
                    p.setNamaProduk(params.get("nama_produk"));
                    p.setKodeProduk(params.get("kode_produk"));
                    try { p.setHarga(Double.parseDouble(params.getOrDefault("harga", "0"))); } catch (Exception e) {}
                    try { p.setStok(Integer.parseInt(params.getOrDefault("stok", "0"))); } catch (Exception e) {}
                    try { p.setOperatorId(Integer.parseInt(params.getOrDefault("operator_id", "0"))); } catch (Exception e) {}
                    if (id != null && !id.isEmpty()) { p.setId(Integer.parseInt(id)); produkDAO.update(p); }
                    else { produkDAO.insert(p); }
                    redirect(exchange, "/produk");
                }
            } catch (SQLException e) { sendResponse(exchange, 500, "Error: " + e.getMessage()); }
        }

        private void list(HttpExchange exchange, User user) throws IOException, SQLException {
            List<Produk> list = produkDAO.getAll();
            StringBuilder sb = new StringBuilder();
            sb.append("<div class='content-wrapper'><div class='container'>");
            sb.append("<div class='d-flex justify-content-between align-items-center mb-4'>");
            sb.append("<h2 class='page-title mb-0'><i class='bi bi-box me-2'></i>Data Produk</h2>");
            sb.append("<a href='/produk/form' class='btn btn-primary-modern'><i class='bi bi-plus-circle me-1'></i>Tambah Produk</a>");
            sb.append("</div>");
            if (list.isEmpty()) {
                sb.append("<div class='card-modern'><div class='card-body'><div class='empty-state'>");
                sb.append("<i class='bi bi-box'></i><h5>Belum ada produk</h5><p>Tambahkan produk pulsa atau paket data</p>");
                sb.append("<a href='/produk/form' class='btn btn-primary-modern mt-3'><i class='bi bi-plus-circle me-1'></i>Tambah Produk</a>");
                sb.append("</div></div></div>");
            } else {
                sb.append("<div class='card-modern'><div class='card-body p-0'><div class='table-responsive'>");
                sb.append("<table class='table-modern mb-0'><thead><tr><th>ID</th><th>Nama Produk</th><th>Kode</th><th>Harga</th><th>Stok</th><th>Operator</th><th class='text-center'>Aksi</th></tr></thead><tbody>");
                for (Produk p : list) {
                    String stokClass = p.getStok() <= 0 ? "stok-habis" : (p.getStok() <= 5 ? "stok-menipis" : "");
                    String stokBadge = p.getStok() <= 0 ? "<span class='badge bg-danger'>Habis</span>" : 
                        (p.getStok() <= 5 ? "<span class='badge bg-warning text-dark'>" + p.getStok() + "</span>" : 
                        "<span class='badge bg-success'>" + p.getStok() + "</span>");
                    sb.append("<tr class='").append(stokClass).append("'><td><span class='badge bg-secondary'>#").append(p.getId()).append("</span></td>")
                        .append("<td><strong>").append(p.getNamaProduk()).append("</strong></td>")
                        .append("<td><code>").append(p.getKodeProduk()).append("</code></td>")
                        .append("<td><strong class='text-primary'>Rp ").append(fmt(p.getHarga())).append("</strong></td>")
                        .append("<td>").append(stokBadge).append("</td>")
                        .append("<td><span class='badge-role'>").append(nvl(p.getNamaOperator())).append("</span></td>")
                        .append("<td class='text-center'>")
                        .append("<a href='/produk/edit?id=").append(p.getId()).append("' class='btn btn-warning-modern btn-action me-1' title='Edit'><i class='bi bi-pencil'></i></a>")
                        .append("<a href='/produk/hapus?id=").append(p.getId()).append("' class='btn btn-danger-modern btn-action' title='Hapus' onclick='return confirm(\"Yakin ingin menghapus produk ini?\")'><i class='bi bi-trash'></i></a>")
                        .append("</td></tr>");
                }
                sb.append("</tbody></table></div></div></div>");
            }
            sb.append("</div></div>");
            sendResponse(exchange, 200, wrap("Produk", sb.toString(), user));
        }

        private void showForm(HttpExchange exchange, User user, Produk p) throws IOException, SQLException {
            boolean edit = p != null;
            List<Operator> operators = operatorDAO.getAll();
            StringBuilder sb = new StringBuilder();
            sb.append("<div class='content-wrapper'><div class='container'>");
            sb.append("<h2 class='page-title'><i class='bi ").append(edit ? "bi-pencil" : "bi-plus-circle").append(" me-2'></i>").append(edit ? "Edit" : "Tambah").append(" Produk</h2>");
            sb.append("<div class='row'><div class='col-md-6'><div class='card-modern'><div class='card-body'>");
            sb.append("<form method='POST' action='/produk' class='form-modern'>");
            if (edit) sb.append("<input type='hidden' name='id' value='").append(p.getId()).append("'>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-tag me-1'></i>Nama Produk</label>")
                .append("<input type='text' name='nama_produk' class='form-control' value='").append(edit ? esc(p.getNamaProduk()) : "").append("' placeholder='Contoh: Pulsa 10.000' required></div>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-upc-scan me-1'></i>Kode Produk</label>")
                .append("<input type='text' name='kode_produk' class='form-control' value='").append(edit ? esc(p.getKodeProduk()) : "").append("' placeholder='Contoh: PLS10' required></div>");
            sb.append("<div class='row'><div class='col-md-6 mb-3'><label class='form-label'><i class='bi bi-currency-dollar me-1'></i>Harga</label>")
                .append("<input type='number' name='harga' class='form-control' value='").append(edit ? String.format("%.0f", p.getHarga()) : "0").append("' required></div>");
            sb.append("<div class='col-md-6 mb-3'><label class='form-label'><i class='bi bi-box-seam me-1'></i>Stok</label>")
                .append("<input type='number' name='stok' class='form-control' value='").append(edit ? p.getStok() : "0").append("' required></div></div>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-hdd-stack me-1'></i>Operator</label><select name='operator_id' class='form-select'>");
            for (Operator op : operators) {
                sb.append("<option value='").append(op.getId()).append("'")
                    .append(edit && p.getOperatorId() == op.getId() ? " selected" : "")
                    .append(">").append(op.getNamaOperator()).append("</option>");
            }
            sb.append("</select></div>");
            sb.append("<div class='d-flex gap-2'>");
            sb.append("<button type='submit' class='btn btn-primary-modern'><i class='bi bi-check-lg me-1'></i>Simpan</button>");
            sb.append("<a href='/produk' class='btn btn-secondary-modern'><i class='bi bi-arrow-left me-1'></i>Kembali</a>");
            sb.append("</div></form></div></div></div></div>");
            sb.append("</div></div>");
            sendResponse(exchange, 200, wrap("Form Produk", sb.toString(), user));
        }
    }

    // ==================== OPERATOR ====================
    static class OperatorHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = authenticate(exchange);
            if (user == null) return;
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String query = exchange.getRequestURI().getQuery();
            try {
                if ("GET".equals(method)) {
                    if (path.contains("/form") || path.contains("/edit")) {
                        Operator op = null;
                        if (query != null && query.startsWith("id=")) op = operatorDAO.getById(Integer.parseInt(query.substring(3)));
                        showForm(exchange, user, op);
                    } else if (path.contains("/hapus") && query != null && query.startsWith("id=")) {
                        operatorDAO.delete(Integer.parseInt(query.substring(3)));
                        redirect(exchange, "/operator");
                    } else {
                        list(exchange, user);
                    }
                } else if ("POST".equals(method)) {
                    Map<String, String> params = parseForm(readBody(exchange));
                    String id = params.get("id");
                    Operator op = new Operator();
                    op.setNamaOperator(params.get("nama_operator"));
                    op.setKode(params.get("kode"));
                    if (id != null && !id.isEmpty()) { op.setId(Integer.parseInt(id)); operatorDAO.update(op); }
                    else { operatorDAO.insert(op); }
                    redirect(exchange, "/operator");
                }
            } catch (SQLException e) { sendResponse(exchange, 500, "Error: " + e.getMessage()); }
        }

        private void list(HttpExchange exchange, User user) throws IOException, SQLException {
            List<Operator> list = operatorDAO.getAll();
            StringBuilder sb = new StringBuilder();
            sb.append("<div class='content-wrapper'><div class='container'>");
            sb.append("<div class='d-flex justify-content-between align-items-center mb-4'>");
            sb.append("<h2 class='page-title mb-0'><i class='bi bi-hdd-stack me-2'></i>Data Operator</h2>");
            sb.append("<a href='/operator/form' class='btn btn-primary-modern'><i class='bi bi-plus-circle me-1'></i>Tambah Operator</a>");
            sb.append("</div>");
            if (list.isEmpty()) {
                sb.append("<div class='card-modern'><div class='card-body'><div class='empty-state'>");
                sb.append("<i class='bi bi-hdd-stack'></i><h5>Belum ada operator</h5><p>Tambahkan operator telekomunikasi</p>");
                sb.append("<a href='/operator/form' class='btn btn-primary-modern mt-3'><i class='bi bi-plus-circle me-1'></i>Tambah Operator</a>");
                sb.append("</div></div></div>");
            } else {
                sb.append("<div class='card-modern'><div class='card-body p-0'><div class='table-responsive'>");
                sb.append("<table class='table-modern mb-0'><thead><tr><th>ID</th><th>Nama Operator</th><th>Kode</th><th class='text-center'>Aksi</th></tr></thead><tbody>");
                for (Operator op : list) {
                    sb.append("<tr><td><span class='badge bg-secondary'>#").append(op.getId()).append("</span></td>")
                        .append("<td><strong>").append(op.getNamaOperator()).append("</strong></td>")
                        .append("<td><code>").append(op.getKode()).append("</code></td>")
                        .append("<td class='text-center'>")
                        .append("<a href='/operator/edit?id=").append(op.getId()).append("' class='btn btn-warning-modern btn-action me-1' title='Edit'><i class='bi bi-pencil'></i></a>")
                        .append("<a href='/operator/hapus?id=").append(op.getId()).append("' class='btn btn-danger-modern btn-action' title='Hapus' onclick='return confirm(\"Yakin ingin menghapus operator ini?\")'><i class='bi bi-trash'></i></a>")
                        .append("</td></tr>");
                }
                sb.append("</tbody></table></div></div></div>");
            }
            sb.append("</div></div>");
            sendResponse(exchange, 200, wrap("Operator", sb.toString(), user));
        }

        private void showForm(HttpExchange exchange, User user, Operator op) throws IOException {
            boolean edit = op != null;
            StringBuilder sb = new StringBuilder();
            sb.append("<div class='content-wrapper'><div class='container'>");
            sb.append("<h2 class='page-title'><i class='bi ").append(edit ? "bi-pencil" : "bi-plus-circle").append(" me-2'></i>").append(edit ? "Edit" : "Tambah").append(" Operator</h2>");
            sb.append("<div class='row'><div class='col-md-6'><div class='card-modern'><div class='card-body'>");
            sb.append("<form method='POST' action='/operator' class='form-modern'>");
            if (edit) sb.append("<input type='hidden' name='id' value='").append(op.getId()).append("'>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-building me-1'></i>Nama Operator</label>")
                .append("<input type='text' name='nama_operator' class='form-control' value='").append(edit ? esc(op.getNamaOperator()) : "").append("' placeholder='Contoh: Telkomsel' required></div>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-upc-scan me-1'></i>Kode Operator</label>")
                .append("<input type='text' name='kode' class='form-control' value='").append(edit ? esc(op.getKode()) : "").append("' placeholder='Contoh: TEL' required></div>");
            sb.append("<div class='d-flex gap-2'>");
            sb.append("<button type='submit' class='btn btn-primary-modern'><i class='bi bi-check-lg me-1'></i>Simpan</button>");
            sb.append("<a href='/operator' class='btn btn-secondary-modern'><i class='bi bi-arrow-left me-1'></i>Kembali</a>");
            sb.append("</div></form></div></div></div></div>");
            sb.append("</div></div>");
            sendResponse(exchange, 200, wrap("Form Operator", sb.toString(), user));
        }
    }

    // ==================== USER ====================
    static class UserHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = authenticate(exchange);
            if (user == null) return;
            if (!"admin".equals(user.getRole())) {
                sendResponse(exchange, 403, "<div class='container mt-5'><div class='alert alert-modern alert-danger'><i class='bi bi-shield-exclamation me-2'></i>Akses ditolak. Hanya admin yang dapat mengelola pengguna.</div></div>");
                return;
            }
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String query = exchange.getRequestURI().getQuery();
            try {
                if ("GET".equals(method)) {
                    if (path.contains("/form") || path.contains("/edit")) {
                        User u = null;
                        if (query != null && query.startsWith("id=")) u = userDAO.getById(Integer.parseInt(query.substring(3)));
                        showForm(exchange, user, u);
                    } else if (path.contains("/hapus") && query != null && query.startsWith("id=")) {
                        userDAO.delete(Integer.parseInt(query.substring(3)));
                        redirect(exchange, "/user");
                    } else {
                        list(exchange, user);
                    }
                } else if ("POST".equals(method)) {
                    Map<String, String> params = parseForm(readBody(exchange));
                    String id = params.get("id");
                    User u = new User();
                    u.setUsername(params.get("username"));
                    u.setNama(params.get("nama"));
                    String password = params.get("password");
                    if (password != null && !password.isEmpty()) u.setPassword(password);
                    u.setRole(params.get("role"));
                    u.setStatus(params.get("status"));
                    if (id != null && !id.isEmpty()) { u.setId(Integer.parseInt(id)); userDAO.update(u); }
                    else { userDAO.insert(u); }
                    redirect(exchange, "/user");
                }
            } catch (SQLException e) { sendResponse(exchange, 500, "Error: " + e.getMessage()); }
        }

        private void list(HttpExchange exchange, User user) throws IOException, SQLException {
            List<User> list = userDAO.getAll();
            StringBuilder sb = new StringBuilder();
            sb.append("<div class='content-wrapper'><div class='container'>");
            sb.append("<div class='d-flex justify-content-between align-items-center mb-4'>");
            sb.append("<h2 class='page-title mb-0'><i class='bi bi-shield-lock me-2'></i>Data Pengguna</h2>");
            sb.append("<a href='/user/form' class='btn btn-primary-modern'><i class='bi bi-plus-circle me-1'></i>Tambah Pengguna</a>");
            sb.append("</div>");
            if (list.isEmpty()) {
                sb.append("<div class='card-modern'><div class='card-body'><div class='empty-state'>");
                sb.append("<i class='bi bi-shield-lock'></i><h5>Belum ada pengguna</h5><p>Tambahkan pengguna baru</p>");
                sb.append("<a href='/user/form' class='btn btn-primary-modern mt-3'><i class='bi bi-plus-circle me-1'></i>Tambah Pengguna</a>");
                sb.append("</div></div></div>");
            } else {
                sb.append("<div class='card-modern'><div class='card-body p-0'><div class='table-responsive'>");
                sb.append("<table class='table-modern mb-0'><thead><tr><th>ID</th><th>Username</th><th>Nama</th><th>Role</th><th>Status</th><th class='text-center'>Aksi</th></tr></thead><tbody>");
                for (User u : list) {
                    String statusBadge = "aktif".equals(u.getStatus()) ? "<span class='badge-status badge-aktif'><i class='bi bi-check-circle me-1'></i>Aktif</span>" : "<span class='badge-status badge-nonaktif'><i class='bi bi-x-circle me-1'></i>Nonaktif</span>";
                    String roleBadge = "<span class='badge-role'>" + u.getRole().substring(0, 1).toUpperCase() + u.getRole().substring(1) + "</span>";
                    sb.append("<tr><td><span class='badge bg-secondary'>#").append(u.getId()).append("</span></td>")
                        .append("<td><strong>").append(u.getUsername()).append("</strong></td>")
                        .append("<td>").append(u.getNama()).append("</td>")
                        .append("<td>").append(roleBadge).append("</td>")
                        .append("<td>").append(statusBadge).append("</td>")
                        .append("<td class='text-center'>")
                        .append("<a href='/user/edit?id=").append(u.getId()).append("' class='btn btn-warning-modern btn-action me-1' title='Edit'><i class='bi bi-pencil'></i></a>")
                        .append("<a href='/user/hapus?id=").append(u.getId()).append("' class='btn btn-danger-modern btn-action' title='Hapus' onclick='return confirm(\"Yakin ingin menghapus pengguna ini?\")'><i class='bi bi-trash'></i></a>")
                        .append("</td></tr>");
                }
                sb.append("</tbody></table></div></div></div>");
            }
            sb.append("</div></div>");
            sendResponse(exchange, 200, wrap("Pengguna", sb.toString(), user));
        }

        private void showForm(HttpExchange exchange, User user, User u) throws IOException {
            boolean edit = u != null;
            StringBuilder sb = new StringBuilder();
            sb.append("<div class='content-wrapper'><div class='container'>");
            sb.append("<h2 class='page-title'><i class='bi ").append(edit ? "bi-pencil" : "bi-plus-circle").append(" me-2'></i>").append(edit ? "Edit" : "Tambah").append(" Pengguna</h2>");
            sb.append("<div class='row'><div class='col-md-6'><div class='card-modern'><div class='card-body'>");
            sb.append("<form method='POST' action='/user' class='form-modern'>");
            if (edit) sb.append("<input type='hidden' name='id' value='").append(u.getId()).append("'>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-person me-1'></i>Username</label>")
                .append("<input type='text' name='username' class='form-control' value='").append(edit ? esc(u.getUsername()) : "").append("' placeholder='Masukkan username' required></div>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-card-text me-1'></i>Nama Lengkap</label>")
                .append("<input type='text' name='nama' class='form-control' value='").append(edit ? esc(u.getNama()) : "").append("' placeholder='Masukkan nama lengkap' required></div>");
            sb.append("<div class='mb-3'><label class='form-label'><i class='bi bi-key me-1'></i>Password</label>")
                .append("<input type='password' name='password' class='form-control'").append(edit ? " placeholder='Kosongkan jika tidak diubah'>" : " placeholder='Masukkan password' required>").append("</div>");
            sb.append("<div class='row'><div class='col-md-6 mb-3'><label class='form-label'><i class='bi bi-person-badge me-1'></i>Role</label><select name='role' class='form-select'>");
            String[] roles = {"admin", "kasir", "pemilik"};
            for (String r : roles) {
                sb.append("<option value='").append(r).append("'").append(edit && r.equals(u.getRole()) ? " selected" : "")
                    .append(">").append(r.substring(0, 1).toUpperCase()).append(r.substring(1)).append("</option>");
            }
            sb.append("</select></div>");
            sb.append("<div class='col-md-6 mb-3'><label class='form-label'><i class='bi bi-toggle-on me-1'></i>Status</label><select name='status' class='form-select'>");
            sb.append("<option value='aktif'").append(edit && "aktif".equals(u.getStatus()) ? " selected" : "").append(">Aktif</option>");
            sb.append("<option value='nonaktif'").append(edit && "nonaktif".equals(u.getStatus()) ? " selected" : "").append(">Nonaktif</option>");
            sb.append("</select></div></div>");
            sb.append("<div class='d-flex gap-2'>");
            sb.append("<button type='submit' class='btn btn-primary-modern'><i class='bi bi-check-lg me-1'></i>Simpan</button>");
            sb.append("<a href='/user' class='btn btn-secondary-modern'><i class='bi bi-arrow-left me-1'></i>Kembali</a>");
            sb.append("</div></form></div></div></div></div>");
            sb.append("</div></div>");
            sendResponse(exchange, 200, wrap("Form Pengguna", sb.toString(), user));
        }
    }

    // ==================== TRANSAKSI ====================
    static class TransaksiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = authenticate(exchange);
            if (user == null) return;
            String method = exchange.getRequestMethod();
            try {
                if ("GET".equals(method)) {
                    List<Transaksi> list = transaksiDAO.getAll();
                    List<Pelanggan> pelangganList = pelangganDAO.getAll();
                    List<Produk> produkList = produkDAO.getAll();
                    
                    StringBuilder sb = new StringBuilder();
                    sb.append("<div class='content-wrapper'><div class='container'>");
                    sb.append("<h2 class='page-title'><i class='bi bi-cart-plus me-2'></i>Transaksi Penjualan</h2>");
                    sb.append("<div class='card-modern mb-4'><div class='card-body'>");
                    sb.append("<h5 class='fw-bold mb-3'><i class='bi bi-plus-circle me-2 text-success'></i>Tambah Transaksi Baru</h5>");
                    sb.append("<form method='POST' action='/transaksi' class='row g-3 form-modern'>");
                    sb.append("<div class='col-md-4'><label class='form-label'><i class='bi bi-people me-1'></i>Pelanggan</label><select name='pelanggan_id' class='form-select'>");
                    for (Pelanggan p : pelangganList) {
                        sb.append("<option value='").append(p.getId()).append("'>").append(p.getNama()).append(" - ").append(p.getNoHp()).append("</option>");
                    }
                    sb.append("</select></div>");
                    sb.append("<div class='col-md-4'><label class='form-label'><i class='bi bi-box me-1'></i>Produk</label><select name='produk_id' class='form-select' id='produkSelect' onchange='updateTotal()'>");
                    for (Produk p : produkList) {
                        sb.append("<option value='").append(p.getId()).append("' data-harga='").append(String.format("%.0f", p.getHarga())).append("'>")
                            .append(p.getNamaProduk()).append(" (Rp ").append(fmt(p.getHarga())).append(")</option>");
                    }
                    sb.append("</select></div>");
                    sb.append("<div class='col-md-2'><label class='form-label'><i class='bi bi-sort-numeric-up me-1'></i>Jumlah</label><input type='number' name='jumlah' class='form-control' id='jumlahInput' value='1' min='1' onchange='updateTotal()' required></div>");
                    sb.append("<div class='col-md-2'><label class='form-label'><i class='bi bi-cash me-1'></i>Total</label><input type='text' class='form-control' id='totalDisplay' readonly style='font-weight:700;color:#667eea'></div>");
                    sb.append("<input type='hidden' name='total_harga' id='totalHarga'>");
                    sb.append("<div class='col-12'><button type='submit' class='btn btn-success-modern'><i class='bi bi-cart-check me-1'></i>Simpan Transaksi</button></div>");
                    sb.append("</form></div></div>");
                    
                    sb.append("<script>");
                    sb.append("function updateTotal(){");
                    sb.append("var sel=document.getElementById('produkSelect');");
                    sb.append("var harga=parseFloat(sel.options[sel.selectedIndex].getAttribute('data-harga'))||0;");
                    sb.append("var jml=parseInt(document.getElementById('jumlahInput').value)||1;");
                    sb.append("var total=harga*jml;");
                    sb.append("document.getElementById('totalDisplay').value='Rp '+total.toLocaleString('id-ID');");
                    sb.append("document.getElementById('totalHarga').value=total;");
                    sb.append("}updateTotal();");
                    sb.append("</script>");
                    
                    sb.append("<h5 class='fw-bold mb-3 mt-4'><i class='bi bi-clock-history me-2'></i>Riwayat Transaksi</h5>");
                    if (list.isEmpty()) {
                        sb.append("<div class='card-modern'><div class='card-body'><div class='empty-state'>");
                        sb.append("<i class='bi bi-inbox'></i><h5>Belum ada transaksi</h5><p>Lakukan transaksi penjualan pertama Anda</p>");
                        sb.append("</div></div></div>");
                    } else {
                        sb.append("<div class='card-modern'><div class='card-body p-0'><div class='table-responsive'>");
                        sb.append("<table class='table-modern mb-0'><thead><tr><th>ID</th><th>Pelanggan</th><th>Produk</th><th>Jumlah</th><th>Total</th><th>Tanggal</th><th class='text-center'>Aksi</th></tr></thead><tbody>");
                        for (int i = list.size() - 1; i >= 0; i--) {
                            Transaksi t = list.get(i);
                            sb.append("<tr><td><span class='badge bg-secondary'>#").append(t.getId()).append("</span></td>")
                                .append("<td><i class='bi bi-person-circle me-1 text-primary'></i>").append(nvl(t.getNamaPelanggan())).append("</td>")
                                .append("<td><i class='bi bi-phone me-1 text-success'></i>").append(nvl(t.getNamaProduk())).append("</td>")
                                .append("<td><span class='badge bg-light text-dark'>x").append(t.getJumlah()).append("</span></td>")
                                .append("<td><strong class='text-primary'>Rp ").append(fmt(t.getTotalHarga())).append("</strong></td>")
                                .append("<td><small class='text-muted'><i class='bi bi-calendar3 me-1'></i>").append(nvl(t.getTanggal())).append("</small></td>")
                                .append("<td class='text-center'><a href='/struk?id=").append(t.getId()).append("' class='btn btn-info-modern btn-action' title='Cetak Struk' target='_blank'><i class='bi bi-receipt'></i></a></td></tr>");
                        }
                        sb.append("</tbody></table></div></div></div>");
                    }
                    sb.append("</div></div>");
                    sendResponse(exchange, 200, wrap("Transaksi", sb.toString(), user));
                } else if ("POST".equals(method)) {
                    Map<String, String> params = parseForm(readBody(exchange));
                    int pelangganId = Integer.parseInt(params.get("pelanggan_id"));
                    int produkId = Integer.parseInt(params.get("produk_id"));
                    int jumlah = Integer.parseInt(params.get("jumlah"));
                    double totalHarga = Double.parseDouble(params.getOrDefault("total_harga", "0"));
                    // Ambil harga satuan dari database
                    Produk produk = produkDAO.getById(produkId);
                    double hargaSatuan = (produk != null) ? produk.getHarga() : totalHarga / Math.max(jumlah, 1);
                    // Generate nomor transaksi
                    String noTransaksi = "TRX-" + java.time.LocalDate.now().toString().replace("-", "") + "-" + String.format("%03d", (int)(System.currentTimeMillis() % 1000));
                    Transaksi t = new Transaksi();
                    t.setNoTransaksi(noTransaksi);
                    t.setTanggal(java.time.LocalDate.now());
                    t.setPelangganId(pelangganId);
                    t.setProdukId(produkId);
                    t.setHargaSatuan(hargaSatuan);
                    t.setJumlah(jumlah);
                    t.setTotalHarga(totalHarga);
                    t.setBayar(totalHarga);
                    t.setUserId(user.getId());
                    transaksiDAO.insert(t);
                    redirect(exchange, "/transaksi");
                }
            } catch (SQLException e) { sendResponse(exchange, 500, "Error: " + e.getMessage()); }
        }
    }

    // ==================== LAPORAN ====================
    static class LaporanHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = authenticate(exchange);
            if (user == null) return;
            try {
                List<Transaksi> list = transaksiDAO.getAll();
                List<Produk> produkList = produkDAO.getAll();
                double totalPenjualan = 0;
                for (Transaksi t : list) totalPenjualan += t.getTotalHarga();
                
                StringBuilder sb = new StringBuilder();
                sb.append("<div class='content-wrapper'><div class='container'>");
                sb.append("<h2 class='page-title'><i class='bi bi-file-earmark-bar-graph me-2'></i>Laporan</h2>");
                sb.append("<div class='row mb-4'>");
                sb.append("<div class='col-md-6 mb-3'><div class='card-modern stat-card' style='background:linear-gradient(135deg,#48bb78,#38a169);color:#fff'>" +
                    "<div class='card-body'><i class='bi bi-cash-stack stat-icon'></i><h5>Total Penjualan</h5><h3>Rp ").append(fmt(totalPenjualan)).append("</h3>" +
                    "<div class='stat-footer'><i class='bi bi-arrow-up me-1'></i>Dari ").append(list.size()).append(" transaksi</div></div></div></div>");
                sb.append("<div class='col-md-6 mb-3'><div class='card-modern stat-card' style='background:linear-gradient(135deg,#4299e1,#3182ce);color:#fff'>" +
                    "<div class='card-body'><i class='bi bi-box stat-icon'></i><h5>Total Produk</h5><h3>").append(produkList.size()).append("</h3>" +
                    "<div class='stat-footer'><i class='bi bi-arrow-up me-1'></i>Produk terdaftar</div></div></div></div>");
                sb.append("</div>");
                sb.append("<div class='card-modern mb-4'><div class='card-header-modern'><i class='bi bi-box-seam me-2'></i>Laporan Stok Produk</div>");
                sb.append("<div class='card-body p-0'><div class='table-responsive'>");
                sb.append("<table class='table-modern mb-0'><thead><tr><th>Nama Produk</th><th>Kode</th><th>Stok</th><th>Harga</th><th>Status</th></tr></thead><tbody>");
                for (Produk p : produkList) {
                    String stokClass = p.getStok() <= 0 ? "stok-habis" : (p.getStok() <= 5 ? "stok-menipis" : "");
                    String statusStok = p.getStok() <= 0 ? "<span class='badge bg-danger'>Habis</span>" : 
                        (p.getStok() <= 5 ? "<span class='badge bg-warning text-dark'>Menipis</span>" : "<span class='badge bg-success'>Tersedia</span>");
                    sb.append("<tr class='").append(stokClass).append("'><td><strong>").append(p.getNamaProduk()).append("</strong></td>")
                        .append("<td><code>").append(p.getKodeProduk()).append("</code></td>")
                        .append("<td>").append(p.getStok()).append("</td>")
                        .append("<td><strong>Rp ").append(fmt(p.getHarga())).append("</strong></td>")
                        .append("<td>").append(statusStok).append("</td></tr>");
                }
                sb.append("</tbody></table></div></div></div>");
                sb.append("<div class='card-modern'><div class='card-header-modern'><i class='bi bi-clock-history me-2'></i>Riwayat Transaksi</div>");
                if (list.isEmpty()) {
                    sb.append("<div class='card-body'><div class='empty-state'><i class='bi bi-inbox'></i><h5>Belum ada transaksi</h5></div></div>");
                } else {
                    sb.append("<div class='card-body p-0'><div class='table-responsive'>");
                    sb.append("<table class='table-modern mb-0'><thead><tr><th>ID</th><th>Pelanggan</th><th>Produk</th><th>Jumlah</th><th>Total</th><th>Tanggal</th></tr></thead><tbody>");
                    for (int i = list.size() - 1; i >= 0; i--) {
                        Transaksi t = list.get(i);
                        sb.append("<tr><td><span class='badge bg-secondary'>#").append(t.getId()).append("</span></td>")
                            .append("<td>").append(nvl(t.getNamaPelanggan())).append("</td>")
                            .append("<td>").append(nvl(t.getNamaProduk())).append("</td>")
                            .append("<td>").append(t.getJumlah()).append("</td>")
                            .append("<td><strong>Rp ").append(fmt(t.getTotalHarga())).append("</strong></td>")
                            .append("<td><small class='text-muted'>").append(nvl(t.getTanggal())).append("</small></td></tr>");
                    }
                    sb.append("</tbody></table></div></div>");
                }
                sb.append("</div></div>");
                sb.append("</div></div>");
                sendResponse(exchange, 200, wrap("Laporan", sb.toString(), user));
            } catch (SQLException e) { sendResponse(exchange, 500, "Error: " + e.getMessage()); }
        }
    }

    // ==================== STRUK (CETAK STRUK) ====================
    static class StrukHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = authenticate(exchange);
            if (user == null) return;
            String query = exchange.getRequestURI().getQuery();
            try {
                if (query != null && query.startsWith("id=")) {
                    int id = Integer.parseInt(query.substring(3));
                    Transaksi t = transaksiDAO.getById(id);
                    if (t == null) { sendResponse(exchange, 404, "Transaksi tidak ditemukan"); return; }
                    Pelanggan p = t.getPelangganId() != null ? pelangganDAO.getById(t.getPelangganId()) : null;
                    Produk pr = produkDAO.getById(t.getProdukId());
                    
                    StringBuilder sb = new StringBuilder();
                    sb.append("<!DOCTYPE html><html lang='id'><head><meta charset='UTF-8'>");
                    sb.append("<title>Struk - Amoy Cell</title>");
                    sb.append("<style>");
                    sb.append("*{margin:0;padding:0;box-sizing:border-box}");
                    sb.append("body{font-family:'Courier New',monospace;font-size:12px;padding:20px;max-width:300px;margin:auto}");
                    sb.append(".header{text-align:center;margin-bottom:15px;border-bottom:2px dashed #333;padding-bottom:10px}");
                    sb.append(".header h3{font-size:16px;font-weight:bold}");
                    sb.append(".header p{font-size:11px;color:#555}");
                    sb.append(".line{border-top:1px dashed #333;margin:8px 0}");
                    sb.append(".row{display:flex;justify-content:space-between;padding:2px 0}");
                    sb.append(".total{font-weight:bold;font-size:14px;border-top:2px solid #333;border-bottom:2px solid #333;padding:8px 0;margin:8px 0}");
                    sb.append(".footer{text-align:center;margin-top:15px;border-top:2px dashed #333;padding-top:10px;font-size:11px;color:#555}");
                    sb.append("@media print{body{padding:0}.no-print{display:none}}");
                    sb.append("</style></head><body>");
                    sb.append("<div class='header'>");
                    sb.append("<h3>AMOY CELL</h3>");
                    sb.append("<p>Jl. Contoh No. 123<br>Telp: 0812-3456-7890</p>");
                    sb.append("</div>");
                    sb.append("<div class='row'><span>No:</span><span>").append(nvl(t.getNoTransaksi())).append("</span></div>");
                    sb.append("<div class='row'><span>Tgl:</span><span>").append(nvl(t.getTanggal())).append("</span></div>");
                    sb.append("<div class='row'><span>Kasir:</span><span>").append(nvl(t.getNamaUser())).append("</span></div>");
                    if (p != null) sb.append("<div class='row'><span>Pelanggan:</span><span>").append(p.getNama()).append("</span></div>");
                    sb.append("<div class='line'></div>");
                    sb.append("<div class='row'><span>").append(nvl(pr != null ? pr.getNamaProduk() : "")).append("</span><span>x").append(t.getJumlah()).append("</span></div>");
                    sb.append("<div class='row'><span>@Rp ").append(fmt(t.getHargaSatuan())).append("</span><span>Rp ").append(fmt(t.getTotalHarga())).append("</span></div>");
                    sb.append("<div class='total'><div class='row'><span>TOTAL</span><span>Rp ").append(fmt(t.getTotalHarga())).append("</span></div></div>");
                    sb.append("<div class='row'><span>Bayar</span><span>Rp ").append(fmt(t.getBayar())).append("</span></div>");
                    sb.append("<div class='row'><span>Kembali</span><span>Rp ").append(fmt(t.getKembalian())).append("</span></div>");
                    sb.append("<div class='footer'>");
                    sb.append("<p>Terima kasih telah berbelanja</p>");
                    sb.append("<p>Barang yang sudah dibeli tidak dapat dikembalikan</p>");
                    sb.append("<br><button class='no-print' onclick='window.print()' style='padding:8px 20px;background:#667eea;color:#fff;border:none;border-radius:5px;cursor:pointer'>Cetak Struk</button>");
                    sb.append("</div></body></html>");
                    sendResponse(exchange, 200, sb.toString());
                } else {
                    redirect(exchange, "/transaksi");
                }
            } catch (SQLException e) { sendResponse(exchange, 500, "Error: " + e.getMessage()); }
        }
    }

    // ==================== STOK (PENGELOLAAN STOK) ====================
    static class StokHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = authenticate(exchange);
            if (user == null) return;
            String method = exchange.getRequestMethod();
            try {
                if ("POST".equals(method)) {
                    Map<String, String> params = parseForm(readBody(exchange));
                    int produkId = Integer.parseInt(params.get("produk_id"));
                    int tambahStok = Integer.parseInt(params.getOrDefault("tambah_stok", "0"));
                    Produk p = produkDAO.getById(produkId);
                    if (p != null) {
                        p.setStok(p.getStok() + tambahStok);
                        produkDAO.update(p);
                    }
                    redirect(exchange, "/stok");
                    return;
                }
                
                List<Produk> list = produkDAO.getAll();
                List<Operator> operators = operatorDAO.getAll();
                java.util.Map<Integer, String> opMap = new java.util.HashMap<>();
                for (Operator op : operators) opMap.put(op.getId(), op.getNamaOperator());
                
                StringBuilder sb = new StringBuilder();
                sb.append("<div class='content-wrapper'><div class='container'>");
                sb.append("<h2 class='page-title'><i class='bi bi-box-seam me-2'></i>Pengelolaan Stok</h2>");
                sb.append("<div class='row mb-4'>");
                sb.append("<div class='col-md-4 mb-3'>");
                sb.append("<div class='card-modern stat-card' style='background:linear-gradient(135deg,#48bb78,#38a169);color:#fff'>");
                sb.append("<div class='card-body'><i class='bi bi-box stat-icon'></i><h5>Total Produk</h5><h3>").append(list.size()).append("</h3>");
                int totalStok = 0; int stokHabis = 0; int stokMenipis = 0;
                for (Produk p : list) { totalStok += p.getStok(); if (p.getStok() <= 0) stokHabis++; else if (p.getStok() <= 5) stokMenipis++; }
                sb.append("<div class='stat-footer'>Total stok: ").append(totalStok).append("</div></div></div></div>");
                sb.append("<div class='col-md-4 mb-3'>");
                sb.append("<div class='card-modern stat-card' style='background:linear-gradient(135deg,#fc8181,#e53e3e);color:#fff'>");
                sb.append("<div class='card-body'><i class='bi bi-x-circle stat-icon'></i><h5>Stok Habis</h5><h3>").append(stokHabis).append("</h3>");
                sb.append("<div class='stat-footer'>Produk perlu diisi ulang</div></div></div></div>");
                sb.append("<div class='col-md-4 mb-3'>");
                sb.append("<div class='card-modern stat-card' style='background:linear-gradient(135deg,#f6ad55,#dd6b20);color:#fff'>");
                sb.append("<div class='card-body'><i class='bi bi-exclamation-triangle stat-icon'></i><h5>Stok Menipis</h5><h3>").append(stokMenipis).append("</h3>");
                sb.append("<div class='stat-footer'>Stok &le; 5</div></div></div></div></div>");
                
                sb.append("<div class='card-modern'><div class='card-body p-0'><div class='table-responsive'>");
                sb.append("<table class='table-modern mb-0'><thead><tr><th>Produk</th><th>Operator</th><th>Stok Saat Ini</th><th>Status</th><th class='text-center'>Tambah Stok</th></tr></thead><tbody>");
                for (Produk p : list) {
                    String stokClass = p.getStok() <= 0 ? "stok-habis" : (p.getStok() <= 5 ? "stok-menipis" : "");
                    String statusStok = p.getStok() <= 0 ? "<span class='badge bg-danger'>Habis</span>" : 
                        (p.getStok() <= 5 ? "<span class='badge bg-warning text-dark'>Menipis</span>" : "<span class='badge bg-success'>Tersedia</span>");
                    sb.append("<tr class='").append(stokClass).append("'>");
                    sb.append("<td><strong>").append(p.getNamaProduk()).append("</strong><br><small class='text-muted'>").append(p.getKodeProduk()).append("</small></td>");
                    sb.append("<td><span class='badge-role'>").append(opMap.getOrDefault(p.getOperatorId(), "-")).append("</span></td>");
                    sb.append("<td><strong>").append(p.getStok()).append("</strong></td>");
                    sb.append("<td>").append(statusStok).append("</td>");
                    sb.append("<td class='text-center'>");
                    sb.append("<form method='POST' action='/stok' class='d-flex gap-1 justify-content-center align-items-center'>");
                    sb.append("<input type='hidden' name='produk_id' value='").append(p.getId()).append("'>");
                    sb.append("<input type='number' name='tambah_stok' class='form-control form-control-sm' style='width:80px' value='10' min='1' required>");
                    sb.append("<button type='submit' class='btn btn-success-modern btn-action' title='Tambah Stok'><i class='bi bi-plus-lg'></i></button>");
                    sb.append("</form></td></tr>");
                }
                sb.append("</tbody></table></div></div></div>");
                sb.append("</div></div>");
                sendResponse(exchange, 200, wrap("Stok", sb.toString(), user));
            } catch (SQLException e) { sendResponse(exchange, 500, "Error: " + e.getMessage()); }
        }
    }

    // ==================== STATIC ====================
    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            redirect(exchange, "/login");
        }
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            redirect(exchange, "/login");
        }
    }

    // ==================== API ====================
    static class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            String response = "{\"status\":\"ok\",\"message\":\"Amoy Cell API\"}";
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
        }
    }

    // ==================== HELPERS ====================
    static String wrap(String title, String content, User user) {
        String role = user != null ? user.getRole() : "";
        String nama = user != null ? user.getNama() : "";
        
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='id'><head>");
        sb.append("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        sb.append("<title>").append(title).append(" - Amoy Cell</title>");
        sb.append("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css' rel='stylesheet'>");
        sb.append("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css'>");
        sb.append(CSS);
        sb.append("</head><body>");
        sb.append("<nav class='navbar navbar-expand-lg'>");
        sb.append("<div class='container'>");
        sb.append("<a class='navbar-brand text-white' href='/dashboard'><i class='bi bi-phone me-2'></i>Amoy Cell</a>");
        sb.append("<button class='navbar-toggler border-0' type='button' data-bs-toggle='collapse' data-bs-target='#navbarNav'>");
        sb.append("<span class='navbar-toggler-icon'></span></button>");
        sb.append("<div class='collapse navbar-collapse' id='navbarNav'>");
        sb.append("<ul class='navbar-nav me-auto'>");
        sb.append(navItem("/dashboard", "bi-speedometer2", "Dashboard", title));
        sb.append(navItem("/transaksi", "bi-cart-plus", "Transaksi", title));
        sb.append(navItem("/pelanggan", "bi-people", "Pelanggan", title));
        sb.append(navItem("/produk", "bi-box", "Produk", title));
        sb.append(navItem("/operator", "bi-hdd-stack", "Operator", title));
        if ("admin".equals(role)) {
            sb.append(navItem("/user", "bi-shield-lock", "Pengguna", title));
        }
        sb.append(navItem("/stok", "bi-box-seam", "Stok", title));
        sb.append(navItem("/laporan", "bi-file-earmark-bar-graph", "Laporan", title));
        sb.append("</ul>");
        sb.append("<div class='d-flex align-items-center gap-3'>");
        sb.append("<span class='navbar-text text-white'><i class='bi bi-person-circle me-1'></i>").append(nama).append("</span>");
        sb.append("<a href='/logout' class='btn btn-logout'><i class='bi bi-box-arrow-right me-1'></i>Logout</a>");
        sb.append("</div></div></div></nav>");
        sb.append(content);
        sb.append("<div class='footer-text'><i class='bi bi-phone me-1'></i>Amoy Cell &copy; 2026</div>");
        sb.append("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
        sb.append("</body></html>");
        return sb.toString();
    }

    static String navItem(String path, String icon, String label, String currentTitle) {
        String active = currentTitle.equals(label) ? " active" : "";
        return "<li class='nav-item'><a class='nav-link text-white" + active + "' href='" + path + "'><i class='bi " + icon + " me-1'></i>" + label + "</a></li>";
    }

    static Map<String, String> parseForm(String body) {
        Map<String, String> params = new HashMap<>();
        if (body == null || body.isEmpty()) return params;
        try {
            for (String pair : body.split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) {
                    params.put(java.net.URLDecoder.decode(kv[0], "UTF-8"), 
                               java.net.URLDecoder.decode(kv[1], "UTF-8"));
                }
            }
        } catch (Exception e) {}
        return params;
    }

    static String fmt(double value) {
        return String.format("%,.0f", value);
    }

    static String nvl(Object obj) {
        if (obj == null) return "-";
        String s = obj.toString();
        return s.isEmpty() ? "-" : s;
    }

    static String esc(String s) {
        if (s == null) return "";
        String dq = "&" + "quot;";
        return s.replace("&", "&").replace("<", "<").replace(">", ">")
                .replace("\"", dq).replace("'", "&#39;");
    }
}