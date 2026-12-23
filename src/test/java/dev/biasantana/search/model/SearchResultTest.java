package dev.biasantana.search.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;  
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchResultTest {
   @Test
   @DisplayName("deve criar SearchResult válido e preservar conteúdo")
   void deveCriarSearchResultValidoEPreservarConteudo() {
      // arrange
      int docId = 1;
      String title = " teste ";
      double score = 1.2;
      String snippet = "teste snippet";

      // act
      SearchResult searchResult = new SearchResult(docId, title, score, snippet);

      // assert
      assertEquals(1, searchResult.docId());
      assertEquals("teste", searchResult.title());
      assertEquals(1.2, searchResult.score(), 0.0001);
      assertEquals("teste snippet", searchResult.snippet());
   }


   @ParameterizedTest(name = "docId inválido: {0}") 
   @ValueSource(ints = {0, -1})
   @DisplayName("deve rejeitar docId zero ou negativo")
   void deveRejeitarDocIdInvalido(int docId) {
      IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
              () -> new SearchResult(docId, "teste", 1.2, "teste snippet"));

      assertTrue(exception.getMessage().contains("docId"));
   }


   @ParameterizedTest(name = "title inválido: \"{0}\"")
   @NullAndEmptySource
   @ValueSource(strings = {" ", " \t\n "} )
   @DisplayName("deve rejeitar title nulo, vazio ou em branco")
   void deveRejeitarTitleInvalido(String title) {
      IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
              () -> new SearchResult(1, title, 1.2, "teste snippet"));

      assertTrue(exception.getMessage().contains("title"));
   }
   
   @ParameterizedTest(name = "snippet inválido: \"{0}\"")
   @NullAndEmptySource
   @ValueSource(strings = {" ", " \t\n "} )
   @DisplayName("deve rejeitar snippet nulo, vazio ou em branco")
   void deveRejeitarSnippetInvalido(String snippet) {
      IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
              () -> new SearchResult(1, "teste", 1.2, snippet));

      assertTrue(exception.getMessage().contains("snippet"));
   }

   @ParameterizedTest(name = "score inválido: {0}")
   @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, -1.0})
   @DisplayName("deve rejeitar score NaN, infinito ou negativo")
   void deveRejeitarScoreInvalido(double score) {
      IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
              () -> new SearchResult(1, "teste", score, "teste snippet"));

      assertTrue(exception.getMessage().contains("score"));
   }  
}