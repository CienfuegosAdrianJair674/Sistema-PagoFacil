package com.pagofacil.ordenes.service;

public class ErrorNegocio extends RuntimeException {

    private final int codigo;

    public ErrorNegocio(int codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }
}