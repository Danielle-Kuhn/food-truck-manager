package com.food_truck.service;

import com.food_truck.model.Usuario;
import com.food_truck.repository.UsuarioRepository;
import com.food_truck.security.SenhaUtil;

public class AutenticacaoService {

    private static final int TAMANHO_MINIMO_SENHA = 6;
    private static final int TAMANHO_MAXIMO_USUARIO = 60;

    private final UsuarioRepository repository = new UsuarioRepository();

    public boolean isPrimeiroAcesso() {
        return !repository.existeAlgum();
    }

    /** Cria o administrador. Só é permitido enquanto não houver usuários. */
    public void cadastrarAdministrador(String nome, String senha, String confirmacao) {
        if (!isPrimeiroAcesso()) {
            throw new IllegalArgumentException("O administrador já foi cadastrado.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome de usuário.");
        }
        if (nome.trim().length() > TAMANHO_MAXIMO_USUARIO) {
            throw new IllegalArgumentException(
                    "O usuário deve possuir no máximo " + TAMANHO_MAXIMO_USUARIO + " caracteres."
            );
        }
        if (senha == null || senha.isBlank() || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new IllegalArgumentException(
                    "A senha deve possuir pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres."
            );
        }
        if (!senha.equals(confirmacao)) {
            throw new IllegalArgumentException("As senhas informadas são diferentes.");
        }

        String salt = SenhaUtil.gerarSalt();

        Usuario administrador = new Usuario();
        administrador.setNomeUsuario(nome.trim());
        administrador.setSaltSenha(salt);
        administrador.setHashSenha(SenhaUtil.gerarHash(senha, salt));

        repository.salvar(administrador);
    }

    public Usuario autenticar(String nome, String senha) {
        if (nome == null || nome.isBlank() || senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Informe usuário e senha.");
        }

        return repository.buscarPorNome(nome.trim())
                .filter(Usuario::isAtivo)
                .filter(u -> SenhaUtil.verificar(senha, u.getSaltSenha(), u.getHashSenha()))
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário ou senha inválidos.")
                );
    }
}
