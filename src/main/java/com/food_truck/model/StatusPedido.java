package com.food_truck.model;

public enum StatusPedido {

    ABERTO("Aberto"),
    EM_PREPARACAO("Em preparação"),
    PRONTO("Pronto"),
    FINALIZADO("Finalizado"),
    CANCELADO("Cancelado");

    private final String descricao;

    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    /** Pedidos encerrados não mudam mais de status. */
    public boolean isEncerrado() {
        return this == FINALIZADO || this == CANCELADO;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
