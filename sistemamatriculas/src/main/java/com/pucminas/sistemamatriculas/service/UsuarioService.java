package com.pucminas.sistemamatriculas.service;

import com.pucminas.sistemamatriculas.exception.RegraNegocioException;
import com.pucminas.sistemamatriculas.model.Perfil;
import com.pucminas.sistemamatriculas.model.Usuario;
import com.pucminas.sistemamatriculas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public List<Usuario> listar(Perfil perfil) {
        return perfil == null ? repo.findAll() : repo.findByPerfil(perfil);
    }

    public Usuario buscar(String id) {
        return repo.findById(id).orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }

    public Usuario buscarPorLogin(String login) {
        return repo.findByLogin(login).orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }

    public Usuario atualizarNome(String login, String nome) {
    if (nome == null || nome.isBlank()) throw new RegraNegocioException("Nome é obrigatório.");
    Usuario u = buscarPorLogin(login);
    u.setNome(nome.trim());
    return repo.save(u);
}

    public Usuario criar(Usuario u) {
        if (u.getSenha() == null || u.getSenha().isBlank()) throw new RegraNegocioException("Senha é obrigatória.");
        if (u.getLogin() == null || u.getLogin().isBlank()) throw new RegraNegocioException("Login é obrigatório.");
        if (u.getPerfil() == null) throw new RegraNegocioException("Perfil é obrigatório.");
        if (repo.existsByLogin(u.getLogin())) throw new RegraNegocioException("Login já existe.");
        u.setId(null);
        u.setSenha(encoder.encode(u.getSenha()));
        return repo.save(u);
    }

    public Usuario atualizar(String id, Usuario dados) {
        Usuario u = buscar(id);
        if (!u.getLogin().equals(dados.getLogin()) && repo.existsByLogin(dados.getLogin()))
            throw new RegraNegocioException("Login já existe.");
        u.setNome(dados.getNome());
        u.setLogin(dados.getLogin());
        u.setPerfil(dados.getPerfil());
        if (dados.getSenha() != null && !dados.getSenha().isBlank()) {
            u.setSenha(encoder.encode(dados.getSenha()));
        }
        return repo.save(u);
    }

    public void remover(String id) {
        repo.deleteById(id);
    }
}