package com.pucminas.sistemamatriculas.service;

import com.pucminas.sistemamatriculas.exception.RegraNegocioException;
import com.pucminas.sistemamatriculas.model.Curso;
import com.pucminas.sistemamatriculas.repository.CursoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository repo;

    public List<Curso> listar() { return repo.findAll(); }

    public Curso criar(Curso c) {
        if (c.getNome() == null || c.getNome().isBlank()) throw new RegraNegocioException("Nome do curso é obrigatório.");
        c.setId(null);
        return repo.save(c);
    }

    public Curso atualizar(String id, Curso dados) {
        Curso c = repo.findById(id).orElseThrow(() -> new RegraNegocioException("Curso não encontrado."));
        c.setNome(dados.getNome());
        c.setCreditos(dados.getCreditos());
        return repo.save(c);
    }

    public void remover(String id) { repo.deleteById(id); }
}