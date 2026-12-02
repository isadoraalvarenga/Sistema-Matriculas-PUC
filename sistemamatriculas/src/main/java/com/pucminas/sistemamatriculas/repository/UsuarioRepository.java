package com.pucminas.sistemamatriculas.repository;

import com.pucminas.sistemamatriculas.model.Perfil;
import com.pucminas.sistemamatriculas.model.Usuario;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends MongoRepository<Usuario, String> {
    Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);
    List<Usuario> findByPerfil(Perfil perfil);
}