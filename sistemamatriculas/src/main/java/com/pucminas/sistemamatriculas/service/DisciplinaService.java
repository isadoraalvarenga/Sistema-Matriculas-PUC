package com.pucminas.sistemamatriculas.service;

import com.pucminas.sistemamatriculas.dto.DisciplinaDTO;
import com.pucminas.sistemamatriculas.exception.RegraNegocioException;
import com.pucminas.sistemamatriculas.model.Disciplina;
import com.pucminas.sistemamatriculas.model.StatusDisciplina;
import com.pucminas.sistemamatriculas.model.StatusMatricula;
import com.pucminas.sistemamatriculas.model.Usuario;
import com.pucminas.sistemamatriculas.repository.DisciplinaRepository;
import com.pucminas.sistemamatriculas.repository.MatriculaRepository;
import com.pucminas.sistemamatriculas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DisciplinaService {

    private final DisciplinaRepository repo;
    private final MatriculaRepository matriculaRepo;
    private final UsuarioRepository usuarioRepo;

    private DisciplinaDTO toDTO(Disciplina d) {
        String prof = d.getProfessorId() == null ? "-" :
            usuarioRepo.findById(d.getProfessorId()).map(Usuario::getNome).orElse("-");
        long inscritos = matriculaRepo.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.CONFIRMADA);
        return new DisciplinaDTO(d.getId(), d.getNome(), d.getCodigo(), d.getCreditos(), d.getCursoId(),
            d.getProfessorId(), prof, d.getSemestre(), d.getStatus(), inscritos, MatriculaService.MAX_ALUNOS);
    }

    public List<DisciplinaDTO> listarTodas() {
        return repo.findAll().stream().map(this::toDTO).toList();
    }

    public List<DisciplinaDTO> listarAbertas(String semestre) {
        return repo.findBySemestre(semestre).stream()
            .filter(d -> d.getStatus() == StatusDisciplina.ABERTA || d.getStatus() == StatusDisciplina.LOTADA)
            .map(this::toDTO).toList();
    }

    public List<DisciplinaDTO> listarDoProfessor(String professorId) {
        return repo.findByProfessorId(professorId).stream().map(this::toDTO).toList();
    }

    public Disciplina criar(Disciplina d) {
        if (d.getNome() == null || d.getNome().isBlank()) throw new RegraNegocioException("Nome é obrigatório.");
        if (d.getSemestre() == null || d.getSemestre().isBlank()) throw new RegraNegocioException("Semestre é obrigatório.");
        d.setId(null);
        d.setStatus(StatusDisciplina.ABERTA);
        return repo.save(d);
    }

    public Disciplina atualizar(String id, Disciplina dados) {
        Disciplina d = repo.findById(id).orElseThrow(() -> new RegraNegocioException("Disciplina não encontrada."));
        d.setNome(dados.getNome());
        d.setCodigo(dados.getCodigo());
        d.setCreditos(dados.getCreditos());
        d.setCursoId(dados.getCursoId());
        d.setProfessorId(dados.getProfessorId());
        d.setSemestre(dados.getSemestre());
        return repo.save(d);
    }

    public void remover(String id) { repo.deleteById(id); }
}