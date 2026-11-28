package com.mikrokosmos.api.service;

import com.mikrokosmos.api.model.Produto;
import com.mikrokosmos.api.repository.CategoriaRepository;
import com.mikrokosmos.api.repository.ProdutoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProdutoService {
    private final ProdutoRepository repo;
    private final CategoriaRepository categorias;

    public ProdutoService(ProdutoRepository repo, CategoriaRepository categorias) {
        this.repo = repo;
        this.categorias = categorias;
    }

    public List<Produto> listar() {
        return repo.findAll();
    }

    public Produto buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
    }

    public Produto salvar(Produto p) {
        if (p.getNome() == null || p.getNome().isBlank() || p.getNome().length() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome inválido");
        if (p.getPreco() == null || p.getPreco().signum() <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preço deve ser maior que zero");
        if (p.getCategoria() == null || p.getCategoria().getId() == null
                || !categorias.existsById(p.getCategoria().getId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoria obrigatória e existente");
        return repo.save(p);
    }

    public void remover(Long id) {
        repo.delete(buscar(id));
    }
}
