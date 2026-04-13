package com.savingsapp.savings.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service

public class AuthService {
    @Autowired
    private UserRepository userRepository;
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserEntity cadastrarUsuario(UserRegistrationDTO dados){
        String senhaCriptografada = passwordEncoder.encode(dados.senha());

        UserEntity novoUsuario = new UserEntity(
                dados.nome(),
                dados.email(),
                senhaCriptografada,
                dados.renda(),
                dados.perfilInvestidor()
        );
        return userRepository.save(novoUsuario);
    }

    public String login(UserLoginDTO dados) {

        var usuario = userRepository.findByEmail(dados.email())
                .orElseThrow(() -> new RuntimeException("E-mail ou senha incorretos!"));


        if (!passwordEncoder.matches(dados.senha(), usuario.getPassword())) {
            throw new RuntimeException("E-mail ou senha incorretos!");
        }


        // (Depois aqui é onde vamos gerar o JWT!)
        return "Login realizado com sucesso!";
    }
}
