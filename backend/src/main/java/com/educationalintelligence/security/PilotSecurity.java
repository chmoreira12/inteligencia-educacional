package com.educationalintelligence.security;

import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
class PilotSecurity {
    @Bean
    @Profile("moodle-pilot")
    UserDetailsService pilotUser(Environment env) {
        String username = env.getRequiredProperty("PILOT_USERNAME");
        String password = env.getRequiredProperty("PILOT_PASSWORD");
        if (!username.matches("[A-Za-z0-9_.-]{3,64}") || password.length() < 16
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Credenciais do operador inválidas; use senha de 16 a 72 bytes");
        }
        return new InMemoryUserDetailsManager(User.withUsername(username)
                .password(new BCryptPasswordEncoder().encode(password)).roles("OPERATOR").build());
    }

    @Bean
    @Profile("moodle-pilot")
    SecurityFilterChain pilotChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth.anyRequest().hasRole("OPERATOR"))
                .formLogin(login -> login.defaultSuccessUrl("/", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
                .csrf(csrf -> csrf.spa())
                .build();
    }

    @Bean
    @Profile("!moodle-pilot")
    SecurityFilterChain demoChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .csrf(csrf -> csrf.disable()).build();
    }

    @Bean
    @Profile("moodle-pilot")
    org.springframework.security.crypto.password.PasswordEncoder pilotEncoder() {
        return new BCryptPasswordEncoder();
    }
}
