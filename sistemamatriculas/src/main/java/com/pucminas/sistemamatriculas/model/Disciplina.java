package com.pucminas.sistemamatriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter @Setter @NoArgsConstructor
@Document(collection = "disciplinas")
public class Disciplina {
    @Id
    private String id;
    private String nome;
    private String codigo;
    private int creditos;
    private String cursoId;
    private String professorId;
    private String semestre;
    private StatusDisciplina status = StatusDisciplina.ABERTA;
}