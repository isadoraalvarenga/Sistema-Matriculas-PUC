package com.pucminas.sistemamatriculas.dto;

import com.pucminas.sistemamatriculas.model.TipoMatricula;

public record AlunoDTO(String id, String nome, String login, TipoMatricula tipo) { }