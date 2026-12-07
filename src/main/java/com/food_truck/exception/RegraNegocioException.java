package com.food_truck.exception;

/** Operação recusada por uma regra do sistema; a mensagem é exibida ao usuário. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
