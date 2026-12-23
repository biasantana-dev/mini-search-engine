package dev.biasantana.search.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentTest {
    @Test
    @DisplayName("deve criar documento válido e preservar conteúdo")
    void deveCriarDocumentoValidoEPreservarConteudo() {
        // arrange
        int id = 1;
        String title = " teste ";
        String content = " teste \n conteudo ";
        String path = " teste path ";

        // act
        Document document = new Document(id, title, content, path);

        // assert
        assertEquals(1, document.id());
        assertEquals("teste", document.title());
        assertEquals(" teste \n conteudo ", document.content());
        assertEquals("teste path", document.path());
    }

    @ParameterizedTest(name = "id inválido: {0}") // Teste parametrizado pra ids inválidos
    @ValueSource(ints = {0, -1})
    @DisplayName("deve rejeitar id zero ou negativo")
    void deveRejeitarIdInvalido(int id) { 
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Document(id, "teste", "teste conteudo", "teste path"));
        
        assertTrue(exception.getMessage().contains("id"));
    }

    @ParameterizedTest(name = "title inválido: \"{0}\"") // \"{0}\""  serve pra mostrar o valor do parâmetro no nome do teste
    @NullAndEmptySource 
    @ValueSource(strings = {" ", " \t\n "} )
    @DisplayName("deve rejeitar title nulo, vazio ou em branco")
    void deveRejeitarTitleInvalido(String title) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Document(1, title, "teste conteudo", "teste path"));

        assertTrue(exception.getMessage().contains("title"));
    }

    @ParameterizedTest(name = "content inválido: \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {" ", " \t\n "} )
    @DisplayName("deve rejeitar content nulo, vazio ou só com espaço") 
    void deveRejeitarContentInvalido(String content) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Document(1, "teste", content, "teste path"));

        assertTrue(exception.getMessage().contains("content"));
    }

    @ParameterizedTest(name = "path inválido: \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {" ", " \t\n " })
    @DisplayName("deve rejeitar path nulo, vazio ou só com espaço")
    void deveRejeitarPathInvalido(String path) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Document(1, "teste", "teste conteudo", path));

        assertTrue(exception.getMessage().contains("path"));
    }
}