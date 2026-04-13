package com.savingsapp.savings.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Entity
public class UserEntity {
    //id,nome,email,senha,renda,perfil que serão guardados no banco

    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private float renda;

    @Column(nullable = false)
    private String perfil;

    public UserEntity() {}
    public UserEntity(String nome,String email, String senha,float renda, String perfil){
        this.email = email;
        this.firstName = nome;
        this.renda = renda;
        this.password = senha;
        this.perfil = perfil;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setRenda(float renda) {
        this.renda = renda;
    }

    public float getRenda(){
       return renda;
    }


    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }
}
