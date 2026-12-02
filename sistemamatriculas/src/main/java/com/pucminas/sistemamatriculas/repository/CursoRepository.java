package com.pucminas.sistemamatriculas.repository;

import com.pucminas.sistemamatriculas.model.Curso;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CursoRepository extends MongoRepository<Curso, String> { }