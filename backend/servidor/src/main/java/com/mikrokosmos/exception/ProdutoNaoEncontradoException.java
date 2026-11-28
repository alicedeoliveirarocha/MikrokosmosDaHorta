package com.mikrokosmos.exception;

public class ProdutoNaoEncontradoException extends RuntimeException {
    public ProdutoNaoEncontradoException(int id) {
        super("Produto com id " + id + " não encontrado.");
    }
}

