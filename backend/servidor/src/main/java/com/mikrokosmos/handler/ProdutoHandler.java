package com.mikrokosmos.handler;

import com.mikrokosmos.exception.DadosInvalidosException;
import com.mikrokosmos.exception.ProdutoNaoEncontradoException;
import com.mikrokosmos.model.Produto;
import com.mikrokosmos.service.ProdutoService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * Mikrokosmos
 * Handler: recebe a requisicao HTTP, chama o Service, devolve JSON.
 *
 * Implementacao propria (nao veio de um ProdutoHandler.java original do
 * curso, que nao foi colado aqui) — usa com.sun.net.httpserver, que ja
 * vem no JDK, sem depender de biblioteca externa.
 *
 * Rotas:
 *   GET    /produtos        -> lista todos
 *   GET    /produtos/{id}   -> busca um
 *   POST   /produtos        -> cadastra
 *   PUT    /produtos/{id}   -> atualiza
 *   DELETE /produtos/{id}   -> remove
 */
public class ProdutoHandler implements HttpHandler {

    private static final Pattern ID_NA_URL = Pattern.compile("^/produtos/(\\d+)$");

    private final ProdutoService service;

    public ProdutoHandler() {
        this.service = new ProdutoService();
    }

    public ProdutoHandler(ProdutoService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String metodo = exchange.getRequestMethod();
            String caminho = exchange.getRequestURI().getPath();
            Matcher matcher = ID_NA_URL.matcher(caminho);

            if (caminho.equals("/produtos") && metodo.equals("GET")) {
                listarTodos(exchange);
            } else if (matcher.matches() && metodo.equals("GET")) {
                buscarPorId(exchange, Integer.parseInt(matcher.group(1)));
            } else if (caminho.equals("/produtos") && metodo.equals("POST")) {
                cadastrar(exchange);
            } else if (matcher.matches() && metodo.equals("PUT")) {
                atualizar(exchange, Integer.parseInt(matcher.group(1)));
            } else if (matcher.matches() && metodo.equals("DELETE")) {
                remover(exchange, Integer.parseInt(matcher.group(1)));
            } else {
                responder(exchange, 404, "{\"erro\":\"rota nao encontrada\"}");
            }
        } catch (DadosInvalidosException e) {
            responder(exchange, 400, "{\"erro\":\"" + escapar(e.getMessage()) + "\"}");
        } catch (ProdutoNaoEncontradoException e) {
            responder(exchange, 404, "{\"erro\":\"" + escapar(e.getMessage()) + "\"}");
        } catch (SQLException e) {
            responder(exchange, 500, "{\"erro\":\"falha ao acessar o banco de dados\"}");
        } catch (Exception e) {
            responder(exchange, 500, "{\"erro\":\"erro interno\"}");
        }
    }

    private void listarTodos(HttpExchange exchange) throws SQLException, IOException {
        List<Produto> produtos = service.listarTodos();
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < produtos.size(); i++) {
            if (i > 0) json.append(",");
            json.append(produtoParaJson(produtos.get(i)));
        }
        json.append("]");
        responder(exchange, 200, json.toString());
    }

    private void buscarPorId(HttpExchange exchange, int id) throws SQLException, IOException {
        Produto produto = service.buscarPorId(id);
        responder(exchange, 200, produtoParaJson(produto));
    }

    private void cadastrar(HttpExchange exchange) throws SQLException, IOException {
        Produto produto = jsonParaProduto(lerCorpo(exchange));
        Produto salvo = service.cadastrar(produto);
        responder(exchange, 201, produtoParaJson(salvo));
    }

    private void atualizar(HttpExchange exchange, int id) throws SQLException, IOException {
        Produto produto = jsonParaProduto(lerCorpo(exchange));
        Produto atualizado = service.atualizar(id, produto);
        responder(exchange, 200, produtoParaJson(atualizado));
    }

    private void remover(HttpExchange exchange, int id) throws SQLException, IOException {
        service.remover(id);
        responder(exchange, 204, "");
    }

    // --- JSON manual (sem biblioteca externa) ---

    private String produtoParaJson(Produto p) {
        return "{"
            + "\"id\":" + p.getId() + ","
            + "\"nome\":\"" + escapar(p.getNome()) + "\","
            + "\"descricao\":\"" + escapar(p.getDescricao()) + "\","
            + "\"preco\":" + p.getPreco() + ","
            + "\"disponivel\":" + p.isDisponivel() + ","
            + "\"categoriaId\":" + p.getCategoriaId()
            + "}";
    }

    private Produto jsonParaProduto(String json) {
        Produto p = new Produto();
        p.setNome(extrairString(json, "nome"));
        p.setDescricao(extrairString(json, "descricao"));
        String preco = extrairNumero(json, "preco");
        p.setPreco(preco == null ? null : new BigDecimal(preco));
        String categoriaId = extrairNumero(json, "categoriaId");
        p.setCategoriaId(categoriaId == null ? 0 : Integer.parseInt(categoriaId));
        String disponivel = extrairBooleano(json, "disponivel");
        p.setDisponivel(disponivel == null || Boolean.parseBoolean(disponivel));
        return p;
    }

    private String extrairString(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*\"(.*?)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private String extrairNumero(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*(-?\\d+(\\.\\d+)?)").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private String extrairBooleano(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*(true|false)").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private String escapar(String texto) {
        return texto == null ? "" : texto.replace("\"", "\\\"");
    }

    // --- leitura/escrita HTTP ---

    private String lerCorpo(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void responder(HttpExchange exchange, int status, String corpo) throws IOException {
        byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) {
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }
}