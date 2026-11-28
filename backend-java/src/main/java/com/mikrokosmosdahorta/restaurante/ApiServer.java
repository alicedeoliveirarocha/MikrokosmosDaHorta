package com.mikrokosmosdahorta.restaurante;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ApiServer {

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/pratos", ApiServer::handlePratos);

        server.setExecutor(null);
        server.start();
        System.out.println("Servidor rodando em http://localhost:8080/pratos");
    }

    private static void handlePratos(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "http://localhost:4200");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String json = buscarPratosComoJson();
        byte[] resposta = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, resposta.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(resposta);
        }
    }

    private static String buscarPratosComoJson() {
        String sql = "SELECT id, nome, descricao, preco, categoria FROM pratos WHERE ativo = TRUE";
        StringBuilder json = new StringBuilder("[");

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            boolean primeiro = true;
            while (rs.next()) {
                if (!primeiro) json.append(",");
                primeiro = false;

                json.append("{")
                    .append("\"id\":").append(rs.getInt("id")).append(",")
                    .append("\"nome\":\"").append(escapar(rs.getString("nome"))).append("\",")
                    .append("\"descricao\":\"").append(escapar(rs.getString("descricao"))).append("\",")
                    .append("\"preco\":").append(rs.getBigDecimal("preco")).append(",")
                    .append("\"categoria\":\"").append(escapar(rs.getString("categoria"))).append("\"")
                    .append("}");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        json.append("]");
        return json.toString();
    }

    private static String escapar(String texto) {
        if (texto == null) return "";
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}