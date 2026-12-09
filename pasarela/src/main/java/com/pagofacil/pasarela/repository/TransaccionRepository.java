package com.pagofacil.pasarela.repository;

import com.pagofacil.pasarela.model.Transaccion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TransaccionRepository {

    @Autowired
    TransaccionJpaRepository jpa;

    public Transaccion guardar(Transaccion transaccion) {
        return jpa.save(transaccion);
    }

    public List<Transaccion> buscarTodas() {
        return jpa.findAllByOrderByIdAsc();
    }
}