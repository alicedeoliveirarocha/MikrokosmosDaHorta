package com.mikrokosmos;

import com.mikrokosmos.handler.ProdutoHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class ServidorMikrokosmos {

    public static void main(String[] args) throws IOException {
        int porta = 8080;
        HttpServer servidor = HttpServer.create(new InetSocketAddress(porta), 0);
        servidor.createContext("/produtos", new ProdutoHandler());
        servidor.setExecutor(null);
        servidor.start();
        System.out.println("Servidor Mikrokosmos rodando em http://localhost:" + porta);
    }
}