package com.pucminas.sistemamatriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor
@Document(collection = "cobrancas")
public class Cobranca {
    @Id
    private String id;
    private String alunoId;
    private String semestre;
    private double valorTotal;
    private String status; 
    private LocalDateTime dataNotificacao;
}