package com.pucminas.sistemamatriculas.dto;

import com.pucminas.sistemamatriculas.model.TipoMatricula;

public record MatriculaRequest(String disciplinaId, TipoMatricula tipo) { }