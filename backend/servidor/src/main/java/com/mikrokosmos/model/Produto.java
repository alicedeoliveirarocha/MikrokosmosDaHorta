package com.mikrokosmos.model;

import java.math.BigDecimal;

/*
 * Mikrokosmos (baseado em DaHorta : Capitulo 04)
 * O modelo de um prato do cardapio. E o espelho, em objeto Java, de uma
 * linha da tabela produto criada no Capitulo 03.
 *
 * Repare: preco e BigDecimal, nao double. E o mesmo cuidado do Capitulo 03
 * (dinheiro exato), agora do lado do Java.
 */
public class Produto {

    private int id;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private boolean disponivel = true;
    private int categoriaId;

    public Produto() {
    }

    public Produto(int id, String nome, String descricao, BigDecimal preco,
                   boolean disponivel, int categoriaId) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.disponivel = disponivel;
        this.categoriaId = categoriaId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }

    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }

    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }
}