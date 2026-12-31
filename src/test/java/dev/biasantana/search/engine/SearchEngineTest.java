package dev.biasantana.search.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.biasantana.search.analyzer.TextAnalyzer;
import dev.biasantana.search.index.InvertedIndex;
import dev.biasantana.search.model.Document;
import dev.biasantana.search.ranking.RankingStrategy;
import dev.biasantana.search.ranking.TfIdfStrategy;

public class SearchEngineTest {
    TextAnalyzer textAnalyzer = new TextAnalyzer();
    SnippetGenerator snippetGenerator = new SnippetGenerator(10);

    // invertedIndex preenchido em memória com os documentos de teste
    InvertedIndex invertedIndex = new InvertedIndex(textAnalyzer);

    // TfIdfStrategy real
    TfIdfStrategy tfIdfStrategy = new TfIdfStrategy();

    @Test 
    @DisplayName("Deve lançar exceção ao criar SearchEngine com dependência nula")
    void testSearchEngineWithNullDependency() {
        // tentar instanciar o SearchEngine  4 vezes, trocando uma dependência por null em cada chamada
        
        assertThrows(IllegalArgumentException.class, () -> new SearchEngine(null, textAnalyzer, tfIdfStrategy, snippetGenerator));

        assertThrows(IllegalArgumentException.class, () -> new SearchEngine(invertedIndex, null, tfIdfStrategy, snippetGenerator));

        assertThrows(IllegalArgumentException.class, () -> new SearchEngine(invertedIndex, textAnalyzer, null, snippetGenerator));

        assertThrows(IllegalArgumentException.class, () -> new SearchEngine(invertedIndex, textAnalyzer, tfIdfStrategy, null));        
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar com limite inválido")
    void testSearchWithInvalidLimit() {
        SearchEngine searchEngine = new SearchEngine(invertedIndex, textAnalyzer, tfIdfStrategy, snippetGenerator);

        // passar uma consulta com limit igual a 0 e -3
        assertThrows(IllegalArgumentException.class, () -> {
            searchEngine.search("consulta", 0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            searchEngine.search("consulta", -3);
        });
    }

    @Test 
    @DisplayName("Deve retornar lista vazia ao buscar com consulta nula ou em branco")
    void testSearchWithNullOrBlankQuery() {
        SearchEngine searchEngine = new SearchEngine(invertedIndex, textAnalyzer, tfIdfStrategy, snippetGenerator);
        // indexar documento no InvertedIndex para garantir que o índice não está vazio
        Document doc = new Document(1, "Java programming", "a e mas do até.", "https://example.com/java");
        invertedIndex.indexDocument(doc);

        // testar com nulo
        assertEquals(List.of(), searchEngine.search(null), "Deve retornar lista vazia ao buscar com consulta nula.");

        // testar com string em branco 
        assertEquals(List.of(), searchEngine.search("     "), "Deve retornar lista vazia ao buscar com consulta em branco.");

        // testar com uma frase só de pontuação/stopwords
        assertEquals(List.of(), searchEngine.search("!!! ??? a e mas do até"), "Deve retornar lista vazia ao buscar com consulta só de pontuação/stopwords.");

        // testar uma palavra que não existe em nenhum documento do índice
        assertEquals(List.of(), searchEngine.search("palavraInexistente"), "Deve retornar lista vazia ao buscar por palavra inexistente no índice.");
    }

    @Test
    @DisplayName("Deve retornar resultados ordenados por relevância")
    void testSearchResultsOrderedByRelevance() {        
        InvertedIndex testIndex = new InvertedIndex(textAnalyzer); 

        // termo bem mencionado "java"
        Document doc1 = new Document(1, "Java programming", "Java is a popular programming language. Java is used for building applications.", "https://example.com/java");
    
        // termo pouco mencionado "java"
        Document doc2 = new Document(2, "Python programming", "Java is another popular programming language. It is used for web development, data analysis, and more.", "https://example.com/python");

        // termo não mencionado
        Document doc3 = new Document(3, "JavaScript programming", "JavaScript is a versatile programming language used for web development.", "https://example.com/javascript");

        // indexar os documentos
        testIndex.indexDocument(doc1);
        testIndex.indexDocument(doc2);
        testIndex.indexDocument(doc3);

        SearchEngine searchEngine = new SearchEngine(testIndex, textAnalyzer, tfIdfStrategy, snippetGenerator);
        
        // buscar pelo termo "Java"
        var results = searchEngine.search("Java");

        // verificar se não há mais resultados (doc3 não deve aparecer)
        assertEquals(2, results.size(), "Deve haver apenas 2 resultados, pois o documento 3 não menciona o termo buscado.");

        // verificar se o primeiro resultado é o doc1 (mais relevante)
        assertEquals(1, results.get(0).docId(), "O primeiro resultado deve ser o documento com id 1 (mais relevante).");

        // verificar se o segundo resultado é o doc2 (menos relevante)
        assertEquals(2, results.get(1).docId(), "O segundo resultado deve ser o documento com id 2 (menos relevante).");

        // os scores são maiores que 0 e finitos
        assertTrue(results.get(0).score() > 0 && Double.isFinite(results.get(0).score()), "O score do primeiro resultado deve ser maior que 0 e finito.");

        assertTrue(results.get(1).score() > 0 && Double.isFinite(results.get(1).score()), "O score do segundo resultado deve ser maior que 0 e finito.");

    }

    @Test
    @DisplayName("Deve desempatar resultados com mesmo score pelo menor docId")
    void testSearchResultsTieBreakingByDocId() {
        InvertedIndex testIndex = new InvertedIndex(textAnalyzer);

        Document doc1 = new Document(1, "Doc 1", "Content of document 1.", "https://example.com/doc1");
        Document doc2 = new Document(2, "Doc 2", "Content of document 2.", "https://example.com/doc2");
        Document doc3 = new Document(3, "Doc 3", "Content of document 3.", "https://example.com/doc3");

        testIndex.indexDocument(doc1);
        testIndex.indexDocument(doc2);
        testIndex.indexDocument(doc3);

        // estratégia de ranking falsa que retorna a mesma pontuação para todos os documentos
        RankingStrategy fakeRankingStrategy = new RankingStrategy() {
            @Override
            public Map<Integer, Double> score(List<String> queryTerms, InvertedIndex index) {
                Map<Integer, Double> scores = new HashMap<>();
                scores.put(3, 0.5); // docId 3
                scores.put(1, 0.5); // docId 1
                scores.put(2, 0.5); // docId 2
                return scores;
            }
        };

        // a lista volta exatamente na ordem dos docIds: 1, 2, 3 (menor docId primeiro)
        SearchEngine searchEngine = new SearchEngine(testIndex, textAnalyzer, fakeRankingStrategy, snippetGenerator);
        var results = searchEngine.search("Content");

        assertEquals(3, results.size(), "Deve retornar 3 resultados, pois existem 3 documentos indexados.");        

        assertEquals(1, results.get(0).docId(), "O primeiro resultado deve ser o documento com id 1 (menor docId).");
        assertEquals(2, results.get(1).docId(), "O segundo resultado deve ser o documento com id 2 (segundo menor docId).");
        assertEquals(3, results.get(2).docId(), "O terceiro resultado deve ser o documento com id 3 (maior docId).");
    }

    @Test
    @DisplayName("Deve retornar apenas os Top-K resultados quando o limite for especificado")
    void testSearchResultsTopKLimit() {
        // indexar 12 docs contendo mesmo termo
        InvertedIndex testIndex = new InvertedIndex(textAnalyzer);
        for (int i = 1; i <= 12; i++) {
            Document doc = new Document(i, "Doc " + i, "Content of document " + i + ".", "https://example.com/doc" + i);
            testIndex.indexDocument(doc);
        }

        // chama search(query) sem passar limite, deve retornar 10 resultados (DEFAULT_RESULT_LIMIT)
        SearchEngine searchEngine = new SearchEngine(testIndex, textAnalyzer, tfIdfStrategy, snippetGenerator);
        var resultsDefaultLimit = searchEngine.search("Content");

        // chama search(query) com limite 5, deve retornar 5 resultados
        var resultsLimit5 = searchEngine.search("Content", 5);

        // chama search(query) com limite 3, deve retornar 3 resultados
        var resultsLimit3 = searchEngine.search("Content", 3);

        // chama search(query) com limite 20, deve retornar 12 resultados (todos os documentos indexados)
        var resultsLimit20 = searchEngine.search("Content", 20);

        assertEquals(10, resultsDefaultLimit.size(), "Deve retornar 10 resultados (DEFAULT_RESULT_LIMIT) quando não for passado limite.");
        assertEquals(5, resultsLimit5.size(), "Deve retornar 5 resultados quando for passado limite 5.");
        assertEquals(3, resultsLimit3.size(), "Deve retornar 3 resultados quando for passado limite 3.");
        assertEquals(12, resultsLimit20.size(), "Deve retornar 12 resultados quando for passado limite 20, pois só existem 12 documentos indexados.");
    }

    @Test
    @DisplayName("Deve preencher corretamente os campos do SearchResult")
    void testSearchResultFields() {
        // Document rejeita conteúdo em branco
        Document doc = new Document(1, "Java programming", "Useful content", "https://example.com/java");

        InvertedIndex testIndex = new InvertedIndex(textAnalyzer);
        testIndex.indexDocument(doc);

        SearchEngine searchEngine = new SearchEngine(testIndex, textAnalyzer, tfIdfStrategy, snippetGenerator);
        var results = searchEngine.search("Java");

        assertEquals(1, results.size(), "Deve retornar 1 resultado.");

        var result = results.get(0);
        
        assertEquals(1, result.docId(), "O docId do resultado deve ser 1.");
        assertEquals("Java programming", result.title(), "O título do resultado deve ser 'Java programming'.");
        assertEquals(doc.content(), result.snippet(), "O snippet do resultado deve usar o conteúdo não vazio.");

        assertTrue(result.score() > 0 && Double.isFinite(result.score()), "O score do resultado deve ser maior que 0 e finito.");
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar documento inexistente no índice")
    void testSearchWithInconsistentIndex() {
        // cria estratégia falsa pra teste
        RankingStrategy fakeRankingStrategy = new RankingStrategy() {
            @Override
            public Map<Integer, Double> score(List<String> queryTerms, InvertedIndex index) {
                Map<Integer, Double> scores = new HashMap<>();
                scores.put(999, 1.0); // docId inexistente
                return scores;
            }
        };

        SearchEngine searchEngine = new SearchEngine(invertedIndex, textAnalyzer, fakeRankingStrategy, snippetGenerator);

        // deve lançar exceção ao tentar buscar o docId inexistente
        assertThrows(IllegalStateException.class, () -> {
            searchEngine.search("any query");
        });
    }
}
