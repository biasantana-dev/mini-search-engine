package dev.biasantana.search.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostingTest {
    @Test
    @DisplayName("deve criar posting válido e preservar conteúdo")
    void deveCriarPostingValidoEPreservarConteudo() {
        // arrange
        int docId = 1;
        int termFrequency = 2;

        // act
        Posting posting = new Posting(docId, termFrequency);

        // assert
        assertEquals(1, posting.docId());
        assertEquals(2, posting.termFrequency());
    }

    @ParameterizedTest(name = "docId inválido: {0}") // Teste parametrizado pra docIds inválidos
    @ValueSource(ints = { 0, -1 })
    @DisplayName("deve rejeitar docId zero ou negativo")
    void deveRejeitarDocIdInvalido(int docId) {
        int termFrequency = 1;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Posting(docId, termFrequency));

        assertTrue(exception.getMessage().contains("docId"));
    }

    @ParameterizedTest(name = "termFrequency inválido: {0}")
    @ValueSource(ints = { 0, -1 })
    @DisplayName("deve rejeitar termFrequency zero ou negativo")
    void deveRejeitarTermFrequencyInvalido(int termFrequency) {
        int docId = 1;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Posting(docId, termFrequency));

        assertTrue(exception.getMessage().contains("termFrequency"));
    }
}
