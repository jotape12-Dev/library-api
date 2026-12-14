package com.jotape.library_api.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Teste de ponta a ponta (HTTP + service + JPA) usando H2 em memória
@SpringBootTest
@AutoConfigureMockMvc
class LivroControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String json(String titulo, String autor, String isbn) {
        return "{\"titulo\":\"" + titulo + "\",\"autor\":\"" + autor + "\",\"isbn\":\"" + isbn + "\"}";
    }

    @Test
    void cadastrarEListar_retorna201ELivroApareceNaLista() throws Exception {
        mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Domain-Driven Design", "Eric Evans", "ISBN-LISTA-1")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.dataCadastro").exists());

        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].isbn", hasItem("ISBN-LISTA-1")));
    }

    @Test
    void cadastrarIsbnDuplicado_retorna409() throws Exception {
        String corpo = json("Livro A", "Autor", "ISBN-DUP-1");
        mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict());
    }

    @Test
    void cadastrarSemTitulo_retorna400() throws Exception {
        mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autor\":\"Autor\",\"isbn\":\"ISBN-SEM-TITULO\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void atualizarEDeletar_inexistente_retorna404() throws Exception {
        mockMvc.perform(put("/livros/999999").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Titulo", "Autor", "ISBN-X")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/livros/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void atualizarEDeletar_livroExistente_retorna204() throws Exception {
        String resposta = mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Titulo", "Autor", "ISBN-CRUD-1")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = resposta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(put("/livros/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Titulo novo", "Autor novo", "ISBN-CRUD-1")))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/livros/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/livros/" + id))
                .andExpect(status().isNotFound());
    }
}
