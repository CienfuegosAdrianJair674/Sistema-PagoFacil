package com.pagofacil.pasarela.repository;

import com.pagofacil.pasarela.model.Transaccion;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Repository
public class TransaccionRepository {

    // aqui se guarda el historial de cobros
    List<Transaccion> lista = new ArrayList<>();
    int contador = 1;

    public Transaccion guardar(Transaccion transaccion) {
        transaccion.setId(contador);
        contador++;
        lista.add(transaccion);
        return transaccion;
    }

    public List<Transaccion> buscarTodas() {
        return lista;
    }
}