package com.mikrokosmos.api.repository;

import com.mikrokosmos.api.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
