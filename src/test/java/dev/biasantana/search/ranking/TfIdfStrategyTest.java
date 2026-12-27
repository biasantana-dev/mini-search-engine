package dev.biasantana.search.ranking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.biasantana.search.analyzer.TextAnalyzer;
import dev.biasantana.search.index.InvertedIndex;
import dev.biasantana.search.model.Document;

public class TfIdfStrategyTest {
    private final TfIdfStrategy strategy = new TfIdfStrategy();

    @Test
    @DisplayName("deve lançar exceção quando queryTerms ou index forem nulos")
    void testScoreWithNullInputs() {
        // index vazio
        InvertedIndex indexVazio = new InvertedIndex(new TextAnalyzer());

        assertThrows(IllegalArgumentException.class, () -> strategy.score(null, indexVazio));
        assertThrows(IllegalArgumentException.class, () -> strategy.score(List.of("termo"), null));
    }

    @Test
    @DisplayName("deve retornar mapa vazio para índice vazio, consulta vazia e termos inexistentes")
    void testScoreWithEmptyInputs() {
        InvertedIndex emptyIndex = new InvertedIndex(new TextAnalyzer());

        // índice vazio
        assertTrue(strategy.score(List.of("termo1", "termo2"), emptyIndex).isEmpty());

        // prepara um índice COM documento pra não cair no retorno antecipado de índicevazio
        InvertedIndex indexWithDocs = new InvertedIndex(new TextAnalyzer());
        indexWithDocs.indexDocument(new Document(1, "Doc", "java busca codigo", "test.txt"));

        // consulta vazia e termos nulos ou só com espaços (com índice populado)
        assertTrue(strategy.score(List.of(), indexWithDocs).isEmpty());
        assertTrue(strategy.score(Arrays.asList(null, "   "), indexWithDocs).isEmpty());

        // termo inexistente em minúsculo (com índice populado)
        assertTrue(strategy.score(List.of("inexistente"), indexWithDocs).isEmpty());
    }

    @Test
    @DisplayName("deve refletir a frequência do termo no documento (TF)")
    void testScoreReflectsTermFrequency() {
        InvertedIndex index = new InvertedIndex(new TextAnalyzer());

        Document doc1 = new Document(1, "Doc 1", "termo termo termo outro", "test.txt");
        Document doc2 = new Document(2, "Doc 2", "termo outro outro outro", "test2.txt");

        index.indexDocument(doc1);
        index.indexDocument(doc2);

        List<String> queryTerms = List.of("termo");
        var scores = strategy.score(queryTerms, index);

        // confere que o doc com mais ocorrências do termo pontua mais alto
        assertTrue(scores.containsKey(1));
        assertTrue(scores.containsKey(2));
        assertTrue(scores.get(1) > scores.get(2));
    }

    @Test
    @DisplayName("deve normalizar a frequência do termo pelo tamanho do documento")
    void testScoreNormalizesByDocumentLength() {
        InvertedIndex index = new InvertedIndex(new TextAnalyzer());

        // indexar 2 documentos onde uma palavra aparece 1 vez em cada, mas um com doc e outro bem mais longo
        Document doc1 = new Document(1, "Doc 1", "termo outro", "test.txt");
        Document doc2 = new Document(2, "Doc 2", "termo outro outro outro outro outro", "test2.txt");

        index.indexDocument(doc1);
        index.indexDocument(doc2);

        // confere que o doc curto pontua mais alto que o longo
        List<String> queryTerms = List.of("termo");
        var scores = strategy.score(queryTerms, index);

        assertTrue(scores.get(1) > scores.get(2));

    }

    @Test
    @DisplayName("deve refletir a raridade do termo (IDF) e aplicar o +1.0")
    void testScoreReflectsTermRarity() {
        TextAnalyzer analyzer = new TextAnalyzer();
        InvertedIndex index = new InvertedIndex(analyzer);

        // indexar 3 documentos do mesmo tamanho, com uma palavra rara(só no doc1) e uma palavra comum (nos 3 docs)
        Document doc1 = new Document(1, "Doc 1", "termoRaro termoComum", "test.txt");
        Document doc2 = new Document(2, "Doc 2", "termoComum outro", "test2.txt");
        Document doc3 = new Document(3, "Doc 3", "termoComum outro", "test3.txt");

        index.indexDocument(doc1);
        index.indexDocument(doc2);
        index.indexDocument(doc3);

        // busca só a rara em uma chamada e só a comum em outra chamada
        List<String> queryTermsRaro = analyzer.tokenize("termoRaro");
        List<String> queryTermsComum = analyzer.tokenize("termoComum");

        // guardar resultado em uma variavel pra não recalcular a cada assert
        var scoresRaro = strategy.score(queryTermsRaro, index);
        var scoresComum = strategy.score(queryTermsComum, index);

        // confere que o doc com a palavra rara pontua mais alto que os docs com a palavra comum e o score comum tem que continuar > 0.0
        assertTrue(scoresRaro.get(1) > scoresComum.get(2));
        assertTrue(scoresComum.get(2) > 0.0);
    }

    // busca 2 palavras onde um doc tem as 2, outro tem só 1 e um terceiro não tem nenhuma
    @Test
    @DisplayName("deve pontuar mais alto documentos que contenham mais termos da consulta")
    void testScoreReflectsMultipleQueryTerms() {
        // confere se quem tem as 2 fica acima de quem tem só 1
        TextAnalyzer analyzer = new TextAnalyzer();
        InvertedIndex index = new InvertedIndex(analyzer);

        Document doc1 = new Document(1, "Doc 1", "termoUm termoDois", "test.txt");
        Document doc2 = new Document(2, "Doc 2", "termoUm", "test2.txt");
        Document doc3 = new Document(3, "Doc 3", "outro", "test3.txt");

        index.indexDocument(doc1);
        index.indexDocument(doc2);
        index.indexDocument(doc3);

        List<String> queryTerms = analyzer.tokenize("termoUm termoDois");
        var scores = strategy.score(queryTerms, index);

        assertTrue(scores.get(1) > scores.get(2));
        assertFalse(scores.containsKey(3));

        double idfTerm1 = Math.log((3.0 + 1.0) / (2.0 + 1.0)) + 1.0; // IDF for termoUm
        double idfTerm2 = Math.log((3.0 + 1.0) / (1.0 + 1.0)) + 1.0; // IDF for termoDois

        int doc1Length = index.getDocumentLength(1);
        int doc2Length = index.getDocumentLength(2);

        // calcula o score esperado manualmente para cada documento
        double expectedScoreDoc1 = (1.0 / doc1Length) * idfTerm1 + (1.0 / doc1Length) * idfTerm2;
        double expectedScoreDoc2 = (1.0 / doc2Length) * idfTerm1;

        // confere se os scores calculados batem com os esperados
        assertEquals(expectedScoreDoc1, scores.get(1), 0.0001);
        assertEquals(expectedScoreDoc2, scores.get(2), 0.0001);

        // confere se a pontuação é a mesma se o termo da query for repetido
        List<String> queryTermsDuplicate = analyzer.tokenize("termoUm termoUm");
        List<String> queryTermsSingle = analyzer.tokenize("termoUm");

        var scoresDuplicate = strategy.score(queryTermsDuplicate, index);
        var scoresSingle = strategy.score(queryTermsSingle, index);

        assertEquals(scoresDuplicate, scoresSingle);
    }
}
