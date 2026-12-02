package com.pucminas.sistemamatriculas.service;

import com.pucminas.sistemamatriculas.dto.AlunoDTO;
import com.pucminas.sistemamatriculas.dto.MatriculaDTO;
import com.pucminas.sistemamatriculas.exception.RegraNegocioException;
import com.pucminas.sistemamatriculas.model.*;
import com.pucminas.sistemamatriculas.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatriculaService {

    public static final int MIN_ALUNOS = 3;
    public static final int MAX_ALUNOS = 60;
    public static final int MAX_OBRIGATORIAS = 4;
    public static final int MAX_OPTATIVAS = 2;

    private final MatriculaRepository matriculaRepo;
    private final DisciplinaRepository disciplinaRepo;
    private final PeriodoMatriculaRepository periodoRepo;
    private final UsuarioRepository usuarioRepo;
    private final CobrancaService cobrancaService;

    public MatriculaDTO matricular(String alunoId, String disciplinaId, TipoMatricula tipo) {
        if (tipo == null) throw new RegraNegocioException("Informe o tipo da matrícula.");

        PeriodoMatricula periodo = periodoRepo.findFirstByAbertoTrue()
            .orElseThrow(() -> new RegraNegocioException("Não há período de matrículas aberto."));
        Disciplina d = disciplinaRepo.findById(disciplinaId)
            .orElseThrow(() -> new RegraNegocioException("Disciplina não encontrada."));

        if (!d.getSemestre().equals(periodo.getSemestre()))
            throw new RegraNegocioException("Disciplina não pertence ao semestre do período aberto.");
        if (d.getStatus() != StatusDisciplina.ABERTA)
            throw new RegraNegocioException("As inscrições para esta disciplina estão encerradas.");
        if (matriculaRepo.existsByAlunoIdAndDisciplinaIdAndStatus(alunoId, disciplinaId, StatusMatricula.CONFIRMADA))
            throw new RegraNegocioException("Você já está matriculado nesta disciplina.");

        long inscritos = matriculaRepo.countByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.CONFIRMADA);
        if (inscritos >= MAX_ALUNOS) {
            d.setStatus(StatusDisciplina.LOTADA);
            disciplinaRepo.save(d);
            throw new RegraNegocioException("Disciplina lotada (máximo de " + MAX_ALUNOS + " alunos).");
        }

        long qtdTipo = matriculaRepo.countByAlunoIdAndSemestreAndTipoAndStatus(
            alunoId, periodo.getSemestre(), tipo, StatusMatricula.CONFIRMADA);
        int limite = tipo == TipoMatricula.OBRIGATORIA ? MAX_OBRIGATORIAS : MAX_OPTATIVAS;
        if (qtdTipo >= limite)
            throw new RegraNegocioException("Limite de " + limite + " disciplinas "
                + (tipo == TipoMatricula.OBRIGATORIA ? "obrigatórias" : "optativas") + " atingido.");

        Matricula m = new Matricula();
        m.setAlunoId(alunoId);
        m.setDisciplinaId(disciplinaId);
        m.setSemestre(periodo.getSemestre());
        m.setTipo(tipo);
        m.setStatus(StatusMatricula.CONFIRMADA);
        m.setDataHora(LocalDateTime.now());
        m = matriculaRepo.save(m);

        if (inscritos + 1 >= MAX_ALUNOS) {
            d.setStatus(StatusDisciplina.LOTADA);
            disciplinaRepo.save(d);
        }

        cobrancaService.notificarMatricula(alunoId, periodo.getSemestre());
        return toDTO(m, d);
    }

    public void cancelar(String alunoId, String matriculaId) {
        periodoRepo.findFirstByAbertoTrue()
            .orElseThrow(() -> new RegraNegocioException("Cancelamentos só são permitidos durante o período de matrículas."));

        Matricula m = matriculaRepo.findById(matriculaId)
            .orElseThrow(() -> new RegraNegocioException("Matrícula não encontrada."));
        if (!m.getAlunoId().equals(alunoId))
            throw new RegraNegocioException("Esta matrícula não pertence a você.");
        if (m.getStatus() != StatusMatricula.CONFIRMADA)
            throw new RegraNegocioException("Matrícula já cancelada.");

        m.setStatus(StatusMatricula.CANCELADA);
        matriculaRepo.save(m);

        disciplinaRepo.findById(m.getDisciplinaId()).ifPresent(d -> {
            if (d.getStatus() == StatusDisciplina.LOTADA) {
                d.setStatus(StatusDisciplina.ABERTA);
                disciplinaRepo.save(d);
            }
        });

        cobrancaService.notificarMatricula(alunoId, m.getSemestre());
    }

    public List<MatriculaDTO> listarDoAluno(String alunoId) {
        return matriculaRepo.findByAlunoId(alunoId).stream()
            .map(m -> toDTO(m, disciplinaRepo.findById(m.getDisciplinaId()).orElse(null)))
            .toList();
    }

    public List<AlunoDTO> alunosDaDisciplina(String professorId, String disciplinaId) {
        Disciplina d = disciplinaRepo.findById(disciplinaId)
            .orElseThrow(() -> new RegraNegocioException("Disciplina não foi encontrada."));
        if (!professorId.equals(d.getProfessorId()))
            throw new RegraNegocioException("Você não leciona esta disciplina.");

        return matriculaRepo.findByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.CONFIRMADA).stream()
            .map(m -> usuarioRepo.findById(m.getAlunoId())
                .map(u -> new AlunoDTO(u.getId(), u.getNome(), u.getLogin(), m.getTipo()))
                .orElse(null))
            .filter(a -> a != null)
            .toList();
    }

    private MatriculaDTO toDTO(Matricula m, Disciplina d) {
        return new MatriculaDTO(m.getId(), m.getDisciplinaId(), d == null ? "-" : d.getNome(),
            m.getTipo(), m.getStatus(), m.getSemestre());
    }
}