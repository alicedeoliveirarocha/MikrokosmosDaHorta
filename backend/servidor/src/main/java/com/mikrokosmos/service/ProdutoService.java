package com.mikrokosmos.service;

import com.mikrokosmos.exception.DadosInvalidosException;
import com.mikrokosmos.exception.ProdutoNaoEncontradoException;
import com.mikrokosmos.model.Produto;
import com.mikrokosmos.repository.ProdutoRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/*
 * Mikrokosmos
 * Service: fica entre o Handler e o Repository, aplicando regras de negocio
 * antes de qualquer produto chegar (ou sair) do banco de dados.
 *
 * O curso DaHorta ainda nao tem essa camada — aqui o Handler fala direto
 * com o Repository. Essa e uma decisao propria do Mikrokosmos.
 */
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService() {
        this.repository = new ProdutoRepository();
    }

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public List<Produto> listarTodos() throws SQLException {
        return repository.listarTodos();
    }

    public Produto buscarPorId(int id) throws SQLException {
        Produto produto = repository.buscarPorId(id);
        if (produto == null) {
            throw new ProdutoNaoEncontradoException(id);
        }
        return produto;
    }

    public Produto cadastrar(Produto produto) throws SQLException {
        validar(produto);
        produto.setId(0);
        return repository.inserir(produto);
    }

    public Produto atualizar(int id, Produto produto) throws SQLException {
        validar(produto);
        buscarPorId(id); // garante que existe antes de tentar atualizar
        produto.setId(id);
        boolean atualizado = repository.atualizar(produto);
        if (!atualizado) {
            throw new ProdutoNaoEncontradoException(id);
        }
        return produto;
    }

    public void remover(int id) throws SQLException {
        buscarPorId(id); // garante que existe antes de tentar remover
        boolean removido = repository.remover(id);
        if (!removido) {
            throw new ProdutoNaoEncontradoException(id);
        }
    }

    private void validar(Produto produto) {
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            throw new DadosInvalidosException("O nome do produto é obrigatório.");
        }
        if (produto.getNome().length() > 100) {
            throw new DadosInvalidosException("O nome do produto deve ter no máximo 100 caracteres.");
        }
        if (produto.getPreco() == null || produto.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
            throw new DadosInvalidosException("O preço deve ser maior que zero.");
        }
        if (produto.getCategoriaId() <= 0) {
            throw new DadosInvalidosException("A categoria do produto é obrigatória.");
        }
    }
}