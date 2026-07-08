package konterpulsa.web;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.*;

public class TemplateUtil {

    public static String navbar(String role, String nama) {
        StringBuilder sb = new StringBuilder();
        sb.append("<nav class=\"navbar navbar-expand-lg navbar-dark bg-primary\">");
        sb.append("<div class=\"container\">");
        sb.append("<a class=\"navbar-brand\" href=\"/dashboard\">Amoy Cell</a>");
        sb.append("<button class=\"navbar-toggler\" type=\"button\" data-bs-toggle=\"collapse\" data-bs-target=\"#navbarNav\">");
        sb.append("<span class=\"navbar-toggler-icon\"></span></button>");
        sb.append("<div class=\"collapse navbar-collapse\" id=\"navbarNav\">");
        sb.append("<ul class=\"navbar-nav me-auto\">");
        sb.append("<li class=\"nav-item\"><a class=\"nav-link\" href=\"/dashboard\">Dashboard</a></li>");
        sb.append("<li class=\"nav-item\"><a class=\"nav-link\" href=\"/transaksi\">Transaksi</a></li>");
        sb.append("<li class=\"nav-item\"><a class=\"nav-link\" href=\"/pelanggan\">Pelanggan</a></li>");
        sb.append("<li class=\"nav-item\"><a class=\"nav-link\" href=\"/produk\">Produk</a></li>");
        sb.append("<li class=\"nav-item\"><a class=\"nav-link\" href=\"/operator\">Operator</a></li>");
        if (role.equals("admin")) {
            sb.append("<li class=\"nav-item\"><a class=\"nav-link\" href=\"/user\">Pengguna</a></li>");
        }
        sb.append("<li class=\"nav-item\"><a class=\"nav-link\" href=\"/laporan\">Laporan</a></li>");
        sb.append("</ul>");
        sb.append("<span class=\"navbar-text text-white me-3\">Halo, ").append(nama).append("</span>");
        sb.append("<a href=\"/logout\" class=\"btn btn-outline-light btn-sm\">Logout</a>");
        sb.append("</div></div></nav>");
        return sb.toString();
    }

    public static String page(String title, String content, String role, String nama) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang=\"id\"><head>");
        sb.append("<meta charset=\"UTF-8\">");
        sb.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        sb.append("<title>").append(title).append(" - Amoy Cell</title>");
        sb.append("<link href=\"https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css\" rel=\"stylesheet\">");
        sb.append("<link rel=\"stylesheet\" href=\"https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css\">");
        sb.append("</head><body>");
        sb.append(navbar(role, nama));
        sb.append("<div class=\"container mt-4\">").append(content).append("</div>");
        sb.append("<script src=\"https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js\"></script>");
        sb.append("</body></html>");
        return sb.toString();
    }

    public static String alert(String message, String type) {
        return "<div class='alert alert-" + type + " alert-dismissible fade show' role='alert'>"
            + message
            + "<button type='button' class='btn-close' data-bs-dismiss='alert'></button></div>";
    }

    public static Map<String, String> parseFormData(String body) {
        Map<String, String> params = new HashMap<>();
        if (body == null || body.isEmpty()) return params;
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                try {
                    params.put(URLDecoder.decode(kv[0], "UTF-8"), 
                               URLDecoder.decode(kv[1], "UTF-8"));
                } catch (UnsupportedEncodingException e) {}
            }
        }
        return params;
    }

    public static String tableHeader(String[] columns) {
        StringBuilder sb = new StringBuilder("<thead class='table-primary'><tr>");
        for (String col : columns) {
            sb.append("<th>").append(col).append("</th>");
        }
        sb.append("<th>Aksi</th></tr></thead>");
        return sb.toString();
    }
}