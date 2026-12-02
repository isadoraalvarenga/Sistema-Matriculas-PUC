package com.pucminas.sistemamatriculas.repository;

import com.pucminas.sistemamatriculas.model.Cobranca;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CobrancaRepository extends MongoRepository<Cobranca, String> {
    Optional<Cobranca> findByAlunoIdAndSemestre(String alunoId, String semestre);
    List<Cobranca> findByAlunoId(String alunoId);
}