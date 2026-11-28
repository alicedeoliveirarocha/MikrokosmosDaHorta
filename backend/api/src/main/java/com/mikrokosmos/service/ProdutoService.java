package com.mikrokosmos.service;

import com.mikrokosmos.dto.ProdutoRequest;
import com.mikrokosmos.dto.ProdutoResponse;
import com.mikrokosmos.exception.RecursoNaoEncontradoException;
import com.mikrokosmos.model.Categoria;
import com.mikrokosmos.model.Produto;
import com.mikrokosmos.repository.CategoriaRepository;
import com.mikrokosmos.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtos;
    private final CategoriaRepository categorias;

    public ProdutoService(ProdutoRepository produtos, CategoriaRepository categorias) {
        this.produtos = produtos;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar(String busca, Integer categoriaId) {
        List<Produto> lista;
        if (busca != null && !busca.isBlank()) {
            lista = produtos.findByNomeContainingIgnoreCase(busca.trim());
        } else if (categoriaId != null) {
            lista = produtos.findByCategoriaId(categoriaId);
        } else {
            lista = produtos.findAll();
        }
        return lista.stream().map(ProdutoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscar(Integer id) {
        return ProdutoResponse.de(obter(id));
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest req) {
        Produto p = new Produto();
        preencher(p, req);
        return ProdutoResponse.de(produtos.save(p));
    }

    @Transactional
    public ProdutoResponse atualizar(Integer id, ProdutoRequest req) {
        Produto p = obter(id);
        preencher(p, req);
        return ProdutoResponse.de(produtos.save(p));
    }

    @Transactional
    public void remover(Integer id) {
        produtos.delete(obter(id));
    }

    private Produto obter(Integer id) {
        return produtos.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + id + " não encontrado."));
    }

    private void preencher(Produto p, ProdutoRequest req) {
        Categoria c = categorias.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria " + req.categoriaId() + " não encontrada."));
        p.setNome(req.nome().trim());
        p.setDescricao(req.descricao());
        p.setPreco(req.preco());
        p.setDisponivel(req.disponivel() == null || req.disponivel());
        p.setCategoria(c);
    }
}
