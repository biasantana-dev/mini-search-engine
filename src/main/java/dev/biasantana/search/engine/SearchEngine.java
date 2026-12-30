package dev.biasantana.search.engine;

import java.util.ArrayList;
import java.util.List;

import dev.biasantana.search.analyzer.TextAnalyzer;
import dev.biasantana.search.index.InvertedIndex;
import dev.biasantana.search.model.SearchResult;
import dev.biasantana.search.ranking.RankingStrategy;

public class SearchEngine {
    // limite padrão de resultado quando ninguem informa um numero
    private static final int DEFAULT_RESULT_LIMIT = 10;

    // atributos imutaveis = InvertedIndex, TextAnalyzer, RankingStrategy, SnippetGenerator
    private final InvertedIndex invertedIndex;
    private final TextAnalyzer textAnalyzer;
    private final RankingStrategy rankingStrategy;
    private final SnippetGenerator snippetGenerator;

    public SearchEngine(InvertedIndex invertedIndex, TextAnalyzer textAnalyzer, RankingStrategy rankingStrategy, SnippetGenerator snippetGenerator) {       
        // validação 
        if (invertedIndex == null) {
            throw new IllegalArgumentException("O índice invertido não pode ser nulo.");
        }

        if (textAnalyzer == null) {
            throw new IllegalArgumentException("O analisador de texto não pode ser nulo.");
        }

        if (rankingStrategy == null) {
            throw new IllegalArgumentException("A estratégia de classificação não pode ser nula.");
        }

        if (snippetGenerator == null) {
            throw new IllegalArgumentException("O gerador de snippet não pode ser nulo.");
        }
        
        this.invertedIndex = invertedIndex;
        this.textAnalyzer = textAnalyzer;
        this.rankingStrategy = rankingStrategy;
        this.snippetGenerator = snippetGenerator;
    }

    // 2 métodos publicos de busca: 

    // 1. busca versão curta
    public List<SearchResult> search(String query) {
        return search(query, DEFAULT_RESULT_LIMIT);
    }

    // 2. busca versão completa
    public List<SearchResult> search(String query, int limit) {
        // validação do limite
        if (limit <= 0) {
            throw new IllegalArgumentException("O limite de resultados deve ser maior que zero.");
        }

        if (query == null || query.isBlank()) {
            // retorna lista vazia se a consulta for nula ou em branco
            return List.of();
        }

        // passa texto de busca pelo método do TextAnalyzer 
        var queryTerms = textAnalyzer.tokenize(query);
        if (queryTerms.isEmpty()) {
            return List.of();
        }
        
        var rankedResults = rankingStrategy.score(queryTerms, invertedIndex);

        // se o mapa estiver vazio, retorna uma lista vazia
        if (rankedResults.isEmpty()) {
            return List.of();
        }

        // ordena resultados
        var sortedResults = rankedResults.entrySet().stream()
            .sorted((e1, e2) -> {
                int scoreComparison = Double.compare(e2.getValue(), e1.getValue());
                if (scoreComparison != 0) {
                    return scoreComparison;    
                }
                    
                // desempate pelo docId crescente  
                return Integer.compare(e1.getKey(), e2.getKey());
            });

        // cortar Top-K: mantém apenas as primeiras limit entradas da lista ordenada
        var topKResults = sortedResults.limit(limit);

        // cria a lista de SearchResult
        List<SearchResult> searchResults = new ArrayList<>();
        
        for (var entry : topKResults.toList()) {
            // busca o Document no InvertedIndex
            var document = invertedIndex.getDocument(entry.getKey())
                .orElseThrow(() -> new IllegalStateException("Documento com docId " + entry.getKey() + " não encontrado no índice invertido."));

            // chama snippetGenerator passando conteúdo, título e termos da consulta
            var snippet = snippetGenerator.generateSnippet(document.content(), document.title(), queryTerms);

            // adiciona o SearchResult na lista
            searchResults.add(new SearchResult(entry.getKey(), document.title(), entry.getValue(), snippet));
        }

        return searchResults;
    }
}
