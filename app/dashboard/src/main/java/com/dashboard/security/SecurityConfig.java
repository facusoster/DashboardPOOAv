package com.dashboard.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        /*
                         * Recursos públicos.
                         */
                        .requestMatchers(
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/error"
                        ).permitAll()
                        /*
                         * Estado técnico de la aplicación.
                         * Exclusivo para ADMIN.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/status"
                        ).hasRole("ADMIN")
                        /*
                         * Administración de usuarios.
                         * Todas las operaciones requieren ADMIN.
                         */
                        .requestMatchers(
                                "/users",
                                "/users/**"
                        ).hasRole("ADMIN")
                        /*
                         * API de recepción de Health Checks.
                         * Exclusiva para ADMIN.
                         */
                        .requestMatchers(
                                "/healthchecks/iis",
                                "/healthchecks/iis/**"
                        ).hasRole("ADMIN")
                        /*
                         * Pantallas administrativas
                         * de aplicaciones.
                         */
                        .requestMatchers(
                                "/applications/new",
                                "/applications/edit/**",
                                "/applications/import"
                        ).hasRole("ADMIN")
                        /*
                         * Operaciones de escritura.
                         * Protegidas independientemente
                         * de la ruta específica.
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/applications",
                                "/applications/**"
                        ).hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/applications",
                                "/applications/**"
                        ).hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/applications",
                                "/applications/**"
                        ).hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/applications",
                                "/applications/**"
                        ).hasRole("ADMIN")
                        /*
                         * Dashboard y consultas.
                         * Accesibles para ADMIN y USER.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/",
                                "/applications",
                                "/applications/**",
                                "/executions",
                                "/executions/**",
                                "/scripts",
                                "/scripts/**",
                                "/dashboard/events"
                        ).hasAnyRole("ADMIN", "USER")
                        /*
                         * Resto de solicitudes:
                         * requieren autenticación.
                         */
                        .anyRequest().authenticated()
                )
                /*
                 * Autenticación por formulario.
                 */
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                /*
                 * Cierre de sesión.
                 */
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    /*
     * Cifrado seguro de contraseñas.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
