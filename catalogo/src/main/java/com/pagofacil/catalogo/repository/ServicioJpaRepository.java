package com.pagofacil.catalogo.repository;

import com.pagofacil.catalogo.entity.ServicioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicioJpaRepository extends JpaRepository<ServicioEntity, Integer> {

    List<ServicioEntity> findAllByOrderByIdAsc();
}