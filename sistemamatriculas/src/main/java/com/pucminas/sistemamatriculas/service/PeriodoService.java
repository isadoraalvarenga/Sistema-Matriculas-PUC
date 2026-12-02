package com.pucminas.sistemamatriculas.service;

import com.pucminas.sistemamatriculas.exception.RegraNegocioException;
import com.pucminas.sistemamatriculas.model.*;
import com.pucminas.sistemamatriculas.repository.DisciplinaRepository;
import com.pucminas.sistemamatriculas.repository.MatriculaRepository;
import com.pucminas.sistemamatriculas.repository.PeriodoMatriculaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PeriodoService {

    private final PeriodoMatriculaRepository repo;
    private final DisciplinaRepository disciplinaRepo;
    private final MatriculaRepository matriculaRepo;
    private final CobrancaService cobrancaService;

    public List<PeriodoMatricula> listar() { return repo.findAll(); }

    public Optional<PeriodoMatricula> atual() { return repo.findFirstByAbertoTrue(); }

    public PeriodoMatricula abrir(PeriodoMatricula p) {
        if (repo.findFirstByAbertoTrue().isPresent())
            throw new RegraNegocioException("Já existe um período de matrículas aberto.");
        if (p.getSemestre() == null || p.getSemestre().isBlank())
            throw new RegraNegocioException("Semestre é obrigatório.");
        p.setId(null);
        p.setAberto(true);
        return repo.save(p);
    }

    /** Encerra o período: disciplinas com menos de 3 alunos são canceladas; as demais ficam ATIVAS. */
    public PeriodoMatricula encerrar(String id) {
        PeriodoMatricula p = repo.findById(id)
            .orElseThrow(() -> new RegraNegocioException("Período não encontrado."));
        if (!p.isAberto()) throw new RegraNegocioException("Período já está encerrado.");

        for (Disciplina d : disciplinaRepo.findBySemestre(p.getSemestre())) {
            List<Matricula> confirmadas =
                matriculaRepo.findByDisciplinaIdAndStatus(d.getId(), StatusMatricula.CONFIRMADA);

            if (confirmadas.size() < MatriculaService.MIN_ALUNOS) {
                d.setStatus(StatusDisciplina.CANCELADA);
                for (Matricula m : confirmadas) {
                    m.setStatus(StatusMatricula.CANCELADA);
                    matriculaRepo.save(m);
                    cobrancaService.notificarMatricula(m.getAlunoId(), p.getSemestre());
                }
            } else {
                d.setStatus(StatusDisciplina.ATIVA);
            }
            disciplinaRepo.save(d);
        }

        p.setAberto(false);
        return repo.save(p);
    }
}