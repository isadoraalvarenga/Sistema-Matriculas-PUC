package com.pucminas.sistemamatriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor
@Document(collection = "matriculas")
public class Matricula {
    @Id
    private String id;
    private String alunoId;
    private String disciplinaId;
    private String semestre;
    private TipoMatricula tipo;
    private StatusMatricula status = StatusMatricula.CONFIRMADA;
    private LocalDateTime dataHora = LocalDateTime.now();
}