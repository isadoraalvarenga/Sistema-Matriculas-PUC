package com.pucminas.sistemamatriculas.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter @Setter @NoArgsConstructor
@Document(collection = "usuarios")
public class Usuario {
    @Id
    private String id;
    private String nome;
    private String login;
    
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha;

    private Perfil perfil;
}