package dev.biasantana.search.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class SnippetGeneratorTest {
    SnippetGenerator snippetGenerator = new SnippetGenerator(10);

    @Test 
    @DisplayName("testa raio invalido")
    public void testInvalidRadius() {
        assertThrows(IllegalArgumentException.class, () -> {
            new SnippetGenerator(0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new SnippetGenerator(-5);
        });
    }


    @Test 
    @DisplayName("testa conteudo ou titulo ausentes")
    public void testMissingContentOrTitle() {

        assertThrows(IllegalArgumentException.class, () -> {
            snippetGenerator.generateSnippet(null, null, null);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            snippetGenerator.generateSnippet("   ", "   ", null);
        });
    }  


    @Test
    @DisplayName("testa fallback para o titulo, caso o conteudo seja nulo ou vazio")
    public void testFallbackToTitle() {
        String title = "Titulo do documento";

        String snippet = snippetGenerator.generateSnippet(null, title, null);
        assertEquals(title, snippet);

        snippet = snippetGenerator.generateSnippet("   ", title, null);
        assertEquals(title, snippet);
    }

    @Test
    @DisplayName("testa cenários de texto curto sem reticências")
    public void testShortTextWithoutEllipses() {
        // frase comm menos de 20 caracteres e um termo que exista nela
        String content = "Teste de snippet";
        String title = "Titulo do doc";

        String snippet = snippetGenerator.generateSnippet(content, title, List.of("teste"));
        assertEquals("Teste de snippet", snippet); 
    }

    // testar match no inicio do conteudo 
    @Test
    @DisplayName("testa match no inicio do conteudo")
    public void testMatchAtStartOfContent() {
        // frase com mais de 40 caracteres e um termo buscado logo no começo (primeira palavra)
        String content = "Lorem ipsum dolor sit amet, consectetur adipiscing";
        String title = "Titulo do doc";

        // não deve começar com ..., deve terminar com ... e deve conter o termo (e não termina com "... ")
        String snippet = snippetGenerator.generateSnippet(content, title, List.of("lorem"));
        
        assertTrue(snippet.startsWith("Lorem"));

        assertTrue(snippet.endsWith("..."));

        assertFalse(snippet.endsWith(" ..."));

    }

    @Test
    @DisplayName("testa match no final do conteudo")
    void testMatchAtEndOfContent() {
        // frase com mais de 40 carecteres e um termo buscado como ultima palavra
        String content = "Lorem ipsum dolor sit amet, consectetur adipiscing elit";
        String title = "Titulo do doc";

        // começa com ..., não termina com ... e deve conter o termo (e não termina com "... ")
        String snippet = snippetGenerator.generateSnippet(content, title, List.of("elit"));
        assertTrue(snippet.endsWith("elit"));

        
        assertTrue(snippet.startsWith("..."));

        assertFalse(snippet.startsWith("... "));
    }

    // testar match no meio, palavras longas e maiúsculas 
    @Test
    @DisplayName("testa match no meio, palavras longas e maiúsculas")
    void testMatchInMiddleWithLongWordsAndUppercase() {
        // frase com pelo menos 15 caracteres antes e 15 depois de uma palavra com mais de 10 letras escrita com maiúsculas/mistas.
        String content = "Lorem ipsum dolor sit amet, CONSECTETUR adipiscing elit";
        String title = "Titulo do doc";

        // começa e termina com ... e contém a palavra inteira com a grafia original
        String snippet = snippetGenerator.generateSnippet(content, title, List.of("consectetur"));
        assertTrue(snippet.startsWith("..."));
        assertTrue(snippet.endsWith("..."));
        assertTrue(snippet.contains("CONSECTETUR"));
    }

    @Test
    @DisplayName("testa varios termos e vence o primeiro no texto")
    void testMultipleTermsAndFirstOccurrenceWins() {
        // frase com termo B perto do inicio e termo A bem no final
        String content = "Lorem ipsum dolor sit amet, consectetur adipiscing elit";
        String title = "Titulo do doc";

        // deve retornar o snippet com o termo B
        String snippet = snippetGenerator.generateSnippet(content, title, List.of("elit", "dolor"));
        assertTrue(snippet.contains("dolor"));
        assertFalse(snippet.contains("elit"));
    }

    @Test
    @DisplayName("testa plano B... fallback quando nenhum termo da consulta é encontrado")
    void testFallbackWhenNoMatch() {
        String content = "Lorem ipsum dolor sit amet, consectetur adipiscing elit";
        String title = "Titulo do doc";

        // não deve começar com ..., termina com ... e traz o começo da frase original 
        String snippet = snippetGenerator.generateSnippet(content, title, null);
        assertTrue(snippet.startsWith("Lorem"));
        assertTrue(snippet.endsWith("..."));
        
        snippet = snippetGenerator.generateSnippet(content, title, List.of());
        assertTrue(snippet.startsWith("Lorem"));
        assertTrue(snippet.endsWith("..."));

        // testar com null e e espaços
        snippet = snippetGenerator.generateSnippet(content, title, Arrays.asList(null, "   "));
        assertTrue(snippet.startsWith("Lorem"));
        assertTrue(snippet.endsWith("..."));

        snippet = snippetGenerator.generateSnippet(content, title, List.of("inexistente"));
        assertTrue(snippet.startsWith("Lorem"));
        assertTrue(snippet.endsWith("..."));
    }

    @Test
    @DisplayName("testa construtor padrão (raio 50)")
    void testDefaultConstructor() {
        SnippetGenerator defaultSnippetGenerator = new SnippetGenerator();
        
        // frase com mais de 140 caracteres e sem match 
        String content = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua teste teste teste teste teste teste teste ";
        String title = "Titulo do doc";

        // não deve começar com ... e termina com ... (e é mais curto que a frase original)
        String snippet = defaultSnippetGenerator.generateSnippet(content, title, null);

        assertTrue(snippet.startsWith("Lorem"));
        assertTrue(snippet.length() < content.length());
        assertTrue(snippet.endsWith("..."));
    }
}


