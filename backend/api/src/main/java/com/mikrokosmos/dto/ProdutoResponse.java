package com.mikrokosmos.dto;

import com.mikrokosmos.model.Produto;
import java.math.BigDecimal;

public record ProdutoResponse(
        Integer id,
        String nome,
        String descricao,
        BigDecimal preco,
        boolean disponivel,
        Integer categoriaId,
        String categoria) {

    public static ProdutoResponse de(Produto p) {
        return new ProdutoResponse(p.getId(), p.getNome(), p.getDescricao(), p.getPreco(),
                p.isDisponivel(), p.getCategoria().getId(), p.getCategoria().getNome());
    }
}
