package com.savingsapp.savings.auth;

import java.math.BigDecimal;

public record UserRegistrationDTO(
        String nome,
        String email,
        String senha,
        BigDecimal renda,
        String perfilInvestidor
) {


}
