package com.pucminas.sistemamatriculas.dto;

import com.pucminas.sistemamatriculas.model.StatusMatricula;
import com.pucminas.sistemamatriculas.model.TipoMatricula;

public record MatriculaDTO(String id, String disciplinaId, String disciplinaNome,TipoMatricula tipo, StatusMatricula status, String semestre) { }