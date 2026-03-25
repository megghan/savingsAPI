package com.savingsapp.savings.auth;

public record UserRegistrationDTO(
        String nome,
        String email,
        String senha,
        int renda,
        String perfilInvestidor
) {


}
