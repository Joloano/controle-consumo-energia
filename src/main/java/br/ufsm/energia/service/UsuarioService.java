package br.ufsm.energia.service;

import br.ufsm.energia.dto.UsuarioRequest;
import br.ufsm.energia.dto.UsuarioResponse;
import br.ufsm.energia.exception.RecursoNaoEncontradoException;
import br.ufsm.energia.exception.RegraNegocioException;
import br.ufsm.energia.model.Usuario;
import br.ufsm.energia.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse cadastrar(UsuarioRequest dados) {
        if (repository.existsByLoginIgnoreCase(dados.login())) {
            throw new RegraNegocioException("Já existe um usuário com esse login");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(dados.nome());
        usuario.setLogin(dados.login());
        // Nunca guardar a senha em texto puro
        usuario.setSenha(passwordEncoder.encode(dados.senha()));
        usuario.setPerfil(dados.perfil());
        return new UsuarioResponse(repository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repository.findAll(Sort.by("id")).stream()
                .map(UsuarioResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return repository.findById(id)
                .map(UsuarioResponse::new)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }
}
