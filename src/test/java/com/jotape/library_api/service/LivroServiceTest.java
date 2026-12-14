package com.jotape.library_api.service;

import com.jotape.library_api.model.Livro;
import com.jotape.library_api.repository.LivroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    @Mock
    private LivroRepository repository;

    @InjectMocks
    private LivroService service;

    private Livro livro(String titulo, String autor, String isbn) {
        Livro livro = new Livro();
        livro.setTitulo(titulo);
        livro.setAutor(autor);
        livro.setIsbn(isbn);
        return livro;
    }

    @Test
    void salvar_isbnNovo_salvaERetornaOLivro() {
        Livro novo = livro("Clean Code", "Robert Martin", "9780132350884");
        when(repository.existsByIsbn("9780132350884")).thenReturn(false);
        when(repository.save(novo)).thenReturn(novo);

        assertSame(novo, service.salvar(novo));
    }

    @Test
    void salvar_isbnDuplicado_retorna409ENaoSalva() {
        when(repository.existsByIsbn("123")).thenReturn(true);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.salvar(livro("Outro", "Autor", "123")));

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void atualizar_alteraTituloEAutorMantendoOIsbn() {
        Livro existente = livro("Titulo antigo", "Autor antigo", "123");
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        service.atualizar(1L, livro("Titulo novo", "Autor novo", "999"));

        assertEquals("Titulo novo", existente.getTitulo());
        assertEquals("Autor novo", existente.getAutor());
        assertEquals("123", existente.getIsbn());
    }

    @Test
    void atualizar_livroInexistente_retorna404() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.atualizar(42L, livro("x", "y", "z")));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
    }

    @Test
    void deletar_livroInexistente_retorna404ENaoApaga() {
        when(repository.existsById(42L)).thenReturn(false);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class, () -> service.deletar(42L));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
        verify(repository, never()).deleteById(any());
    }

    @Test
    void deletar_livroExistente_apaga() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deletar(1L);

        verify(repository).deleteById(1L);
    }
}
