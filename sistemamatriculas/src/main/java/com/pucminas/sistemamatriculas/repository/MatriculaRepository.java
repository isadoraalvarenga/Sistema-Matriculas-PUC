package com.pucminas.sistemamatriculas.repository;

import com.pucminas.sistemamatriculas.model.Matricula;
import com.pucminas.sistemamatriculas.model.StatusMatricula;
import com.pucminas.sistemamatriculas.model.TipoMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {
    List<Matricula> findByAlunoId(String alunoId);
    List<Matricula> findByAlunoIdAndSemestreAndStatus(String alunoId, String semestre, StatusMatricula status);
    List<Matricula> findByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);
    long countByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);
    long countByAlunoIdAndSemestreAndTipoAndStatus(String alunoId, String semestre, TipoMatricula tipo, StatusMatricula status);
    boolean existsByAlunoIdAndDisciplinaIdAndStatus(String alunoId, String disciplinaId, StatusMatricula status);
}