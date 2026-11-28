package com.mikrokosmos.repository;

import com.mikrokosmos.model.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/*
 * Mikrokosmos (baseado em DaHorta : Capitulo 04)
 * Repository: a classe que sabe ler e gravar produtos no banco.
 * Toda comunicacao com o MySQL fica concentrada aqui, separada do resto.
 *
 * Todos os comandos usam PreparedStatement, com ? no lugar dos valores.
 * Isso e correto e seguro: o valor nunca e interpretado como SQL.
 */
public class ProdutoRepository {

    private static final String COLUNAS =
        "id, nome, descricao, preco, disponivel, categoria_id";

    public List<Produto> listarTodos() throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM produto";
        List<Produto> lista = new ArrayList<>();
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Produto buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM produto WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Produto inserir(Produto p) throws SQLException {
        String sql = "INSERT INTO produto (nome, descricao, preco, disponivel, categoria_id) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps =
                 con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, p);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    p.setId(chaves.getInt(1));
                }
            }
        }
        return p;
    }

    public boolean atualizar(Produto p) throws SQLException {
        String sql = "UPDATE produto SET nome = ?, descricao = ?, preco = ?, "
                   + "disponivel = ?, categoria_id = ? WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, p);
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean remover(int id) throws SQLException {
        String sql = "DELETE FROM produto WHERE id = ?";
        try (Connection con = Conexao.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void preencher(PreparedStatement ps, Produto p) throws SQLException {
        ps.setString(1, p.getNome());
        ps.setString(2, p.getDescricao());
        ps.setBigDecimal(3, p.getPreco());
        ps.setBoolean(4, p.isDisponivel());
        ps.setInt(5, p.getCategoriaId());
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getInt("id"));
        p.setNome(rs.getString("nome"));
        p.setDescricao(rs.getString("descricao"));
        p.setPreco(rs.getBigDecimal("preco"));
        p.setDisponivel(rs.getBoolean("disponivel"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        return p;
    }
}