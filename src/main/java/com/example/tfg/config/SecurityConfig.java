package com.example.tfg.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // 1. Cabeceras para el PDF (SameOrigin)
                .headers(headers -> headers
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                )


                // 3. Gestión de Permisos
                .authorizeHttpRequests(auth -> auth
                        // RECURSOS ESTÁTICOS: Muy importante permitir todo bajo /css, /js, etc.
                        .requestMatchers("/css/**", "/js/**", "/logos/**", "/images/**", "/ver-pdf/**").permitAll()

                        // LOGIN: Permitir explícitamente el acceso a la página de login
                        .requestMatchers("/login").permitAll()

                        // El resto de la aplicación requiere ser ADMIN
                        .anyRequest().authenticated()
                )

                // 4. Configuración del Formulario
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login") // El POST del login
                        .defaultSuccessUrl("/admin/home", true)
                        .failureUrl("/login?error")
                        .permitAll() // Esto permite que el flujo de login sea accesible
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.builder()
                .username("admin")
                .password("{noop}KronosKore123")
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(user);
    }
}