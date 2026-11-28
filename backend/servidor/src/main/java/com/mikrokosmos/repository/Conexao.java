package com.mikrokosmos.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * Mikrokosmos (baseado em DaHorta : Capitulo 04)
 * A ponte do Java para o MySQL. Esta classe so sabe abrir uma conexao.
 *
 * Atencao: o usuario e a senha estao escritos no codigo apenas para aprender.
 * Isso e inseguro e sera corrigido futuramente (segredos fora do codigo).
 * Lembre tambem: senha nunca vai para o controle de versao.
 */
public class Conexao {

    private static final String URL = "jdbc:mysql://localhost:3306/restaurante";
    private static final String USUARIO = "root";
    private static final String SENHA = System.getenv("DB_PASSWORD");

    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}