package com.pucminas.sistemamatriculas.service;

import com.pucminas.sistemamatriculas.model.Cobranca;
import com.pucminas.sistemamatriculas.model.Disciplina;
import com.pucminas.sistemamatriculas.model.Matricula;
import com.pucminas.sistemamatriculas.model.StatusMatricula;
import com.pucminas.sistemamatriculas.repository.CobrancaRepository;
import com.pucminas.sistemamatriculas.repository.DisciplinaRepository;
import com.pucminas.sistemamatriculas.repository.MatriculaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CobrancaService {

    public static final double VALOR_CREDITO = 200.0;

    private final CobrancaRepository repo;
    private final MatriculaRepository matriculaRepo;
    private final DisciplinaRepository disciplinaRepo;

    /** Notifica o "sistema de cobranças" recalculando o valor do semestre do aluno. */
    public Cobranca notificarMatricula(String alunoId, String semestre) {
        List<Matricula> ativas = matriculaRepo
            .findByAlunoIdAndSemestreAndStatus(alunoId, semestre, StatusMatricula.CONFIRMADA);

        int creditos = ativas.stream()
            .mapToInt(m -> disciplinaRepo.findById(m.getDisciplinaId()).map(Disciplina::getCreditos).orElse(0))
            .sum();

        Cobranca c = repo.findByAlunoIdAndSemestre(alunoId, semestre).orElseGet(() -> {
            Cobranca nova = new Cobranca();
            nova.setAlunoId(alunoId);
            nova.setSemestre(semestre);
            return nova;
        });
        c.setValorTotal(creditos * VALOR_CREDITO);
        c.setStatus("PENDENTE");
        c.setDataNotificacao(LocalDateTime.now());
        log.info("[COBRANCA] Aluno {} - semestre {} - {} créditos - R$ {}", alunoId, semestre, creditos, c.getValorTotal());
        return repo.save(c);
    }

    public List<Cobranca> listarDoAluno(String alunoId) {
        return repo.findByAlunoId(alunoId);
    }
}