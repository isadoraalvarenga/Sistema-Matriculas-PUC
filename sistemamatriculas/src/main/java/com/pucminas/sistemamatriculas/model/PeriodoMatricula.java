package com.pucminas.sistemamatriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor
@Document(collection = "periodos")
public class PeriodoMatricula {
    @Id
    private String id;
    private String semestre;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private boolean aberto;
}