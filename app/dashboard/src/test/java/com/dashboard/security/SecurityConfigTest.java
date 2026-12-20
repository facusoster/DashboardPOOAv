package com.dashboard.security;

import com.dashboard.controller.api.StatusController;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = StatusController.class)
@Import(SecurityConfig.class)
@EnableWebSecurity
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void adminPuedeConsultarStatus() throws Exception {

        mockMvc.perform(
                get("/status")
                        .with(user("admin").roles("ADMIN"))
        )
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "API OK - Dashboard Running"
                ));
    }

    @Test
    void userNoPuedeConsultarStatus() throws Exception {

        mockMvc.perform(
                get("/status")
                        .with(user("usuario").roles("USER"))
        )
                .andExpect(status().isForbidden());
    }

    @Test
    void anonimoDebeAutenticarseParaConsultarStatus()
            throws Exception {

        mockMvc.perform(get("/status"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void userNoPuedeModificarAplicaciones()
            throws Exception {

        mockMvc.perform(
                post("/applications/save")
                        .with(user("usuario").roles("USER"))
                        .with(csrf())
                        .contentType(
                                MediaType.APPLICATION_FORM_URLENCODED
                        )
        )
                .andExpect(status().isForbidden());
    }

    @Test
    void adminSuperaFiltroDeAutorizacion()
            throws Exception {

        // ApplicationController no está incluido
        // en este contexto reducido de prueba.
        mockMvc.perform(
                post("/applications/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
        )
                .andExpect(status().isNotFound());
    }

    @Test
    void postSinCsrfDebeSerRechazado()
            throws Exception {

        mockMvc.perform(
                post("/applications/save")
                        .with(user("admin").roles("ADMIN"))
        )
                .andExpect(status().isForbidden());
    }
}
