package com.pagofacil.ordenes.repository;

import com.pagofacil.ordenes.entity.OrdenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdenJpaRepository extends JpaRepository<OrdenEntity, Integer> {

    List<OrdenEntity> findAllByOrderByIdAsc();
}