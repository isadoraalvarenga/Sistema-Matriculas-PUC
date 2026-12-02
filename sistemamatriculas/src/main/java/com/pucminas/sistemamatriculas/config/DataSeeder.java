package com.pucminas.sistemamatriculas.config;

import com.pucminas.sistemamatriculas.model.*;
import com.pucminas.sistemamatriculas.repository.*;
import com.pucminas.sistemamatriculas.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;
    private final UsuarioService usuarioService;
    private final CursoRepository cursoRepo;
    private final DisciplinaRepository disciplinaRepo;
    private final PeriodoMatriculaRepository periodoRepo;

    private Usuario usuario(String nome, String login, String senha, Perfil perfil) {
        Usuario u = new Usuario();
        u.setNome(nome); u.setLogin(login); u.setSenha(senha); u.setPerfil(perfil);
        return usuarioService.criar(u);
    }

    private void disciplina(String nome, String codigo, int creditos, String cursoId, String profId) {
        Disciplina d = new Disciplina();
        d.setNome(nome); d.setCodigo(codigo); d.setCreditos(creditos);
        d.setCursoId(cursoId); d.setProfessorId(profId); d.setSemestre("2026/2");
        disciplinaRepo.save(d);
    }

    @Override
    public void run(String... args) {
        if (usuarioRepo.count() > 0) return;

        usuario("Secretaria Geral", "secretaria", "123456", Perfil.SECRETARIA);
        Usuario p1 = usuario("Prof. Glender", "professor", "123456", Perfil.PROFESSOR);
        Usuario p2 = usuario("Profa. Ana Souza", "professor2", "123456", Perfil.PROFESSOR);
        for (int i = 1; i <= 4; i++) usuario("Aluno " + i, "aluno" + i, "123456", Perfil.ALUNO);

        Curso c = new Curso();
        c.setNome("Engenharia de Software"); c.setCreditos(240);
        c = cursoRepo.save(c);

        disciplina("Desenvolvimento e Integração de Aplicações Web", "DIAW", 4, c.getId(), p1.getId());
        disciplina("Engenharia de Requisitos", "ENGREQ", 4, c.getId(), p1.getId());
        disciplina("Banco de Dados", "BD", 4, c.getId(), p2.getId());
        disciplina("Algoritmos e Estruturas de Dados", "AED", 4, c.getId(), p2.getId());
        disciplina("Arquitetura de Software", "ARQ", 4, c.getId(), p1.getId());
        disciplina("Redes de Computadores", "REDES", 2, c.getId(), p2.getId());

        PeriodoMatricula p = new PeriodoMatricula();
        p.setSemestre("2026/2");
        p.setDataInicio(LocalDate.now());
        p.setDataFim(LocalDate.now().plusDays(15));
        p.setAberto(true);
        periodoRepo.save(p);

        System.out.println(">>> Banco populado. Logins: secretaria / professor / aluno1..aluno4 | senha: 123456");
    }
}