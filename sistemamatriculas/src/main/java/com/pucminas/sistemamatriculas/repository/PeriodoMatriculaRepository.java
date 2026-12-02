package com.pucminas.sistemamatriculas.repository;

import com.pucminas.sistemamatriculas.model.PeriodoMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PeriodoMatriculaRepository extends MongoRepository<PeriodoMatricula, String> {
    Optional<PeriodoMatricula> findFirstByAbertoTrue();
}