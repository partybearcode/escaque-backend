package com.escaque.backend.repository;

import com.escaque.backend.entity.Tema;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TemaRepository extends JpaRepository<Tema, Long> {

    Optional<Tema> findByCodigo(String codigo);

    List<Tema> findAllByOrderByIdAsc();
}
