package com.mikrokosmos.repository;

import com.mikrokosmos.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Integer> {
    List<Produto> findByNomeContainingIgnoreCase(String termo);
    List<Produto> findByCategoriaId(Integer categoriaId);
}
