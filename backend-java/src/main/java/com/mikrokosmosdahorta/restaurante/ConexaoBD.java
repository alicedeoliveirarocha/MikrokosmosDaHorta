package com.mikrokosmosdahorta.restaurante;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConexaoBD {

    private static final String URL = "jdbc:mysql://localhost:3306/restaurante";
    private static final String USUARIO = "root";
    private static final String SENHA = System.getenv("DB_PASSWORD");

    public static Connection conectar() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver do MySQL nÃ£o encontrado no classpath", e);
        }
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    public static void main(String[] args) {
        String sql = "SELECT id, nome, preco, categoria FROM pratos";

        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("Conectado ao banco com sucesso!");
            System.out.println("Pratos cadastrados:");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("id") + " - " +
                    rs.getString("nome") + " - R$" +
                    rs.getBigDecimal("preco") + " - " +
                    rs.getString("categoria")
                );
            }

        } catch (SQLException e) {
            System.out.println("Erro ao conectar ou consultar o banco:");
            e.printStackTrace();
        }
    }
}