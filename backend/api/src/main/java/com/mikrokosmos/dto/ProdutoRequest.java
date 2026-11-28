package com.mikrokosmos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank(message = "O nome do produto é obrigatório.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String nome,

        String descricao,

        @NotNull(message = "O preço é obrigatório.")
        @DecimalMin(value = "0.00", inclusive = false, message = "O preço deve ser maior que zero.")
        BigDecimal preco,

        Boolean disponivel,

        @NotNull(message = "A categoria é obrigatória.")
        Integer categoriaId) {
}
