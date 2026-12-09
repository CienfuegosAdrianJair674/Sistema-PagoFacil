package com.pagofacil.pasarela.repository;

import com.pagofacil.pasarela.model.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransaccionJpaRepository extends JpaRepository<Transaccion, Integer> {

    List<Transaccion> findAllByOrderByIdAsc();
}