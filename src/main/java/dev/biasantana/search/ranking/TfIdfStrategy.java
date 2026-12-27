package dev.biasantana.search.ranking;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.biasantana.search.index.InvertedIndex;
import dev.biasantana.search.model.Posting;

public class TfIdfStrategy implements RankingStrategy {
    @Override
    public Map<Integer, Double> score(List<String> queryTerms, InvertedIndex index) {

        if (queryTerms == null || index == null) {
            throw new IllegalArgumentException("queryTerms e index não podem ser nulos");
        }

        if (queryTerms.isEmpty() || index.getDocumentCount() == 0) {
            return Map.of(); // retorna um mapa vazio se não houver termos de consulta ou documentos no índice
        }

        // Map pra armazenar as pontuações dos documentos
        Map<Integer, Double> scores = new HashMap<>();

        // Set pra ignorar termos repetidos na consulta 
        Set<String> uniqueQueryTerms = new HashSet<>(queryTerms);

        for (String term : uniqueQueryTerms) {
            if (term == null || term.isBlank()) {
                continue; // ignora termos nulos ou em branco
            }
           
            // obtém a lista de postings do termo no índice invertido
            List<Posting> postings = index.getPostings(term);

            if (postings.isEmpty()) {
                continue; // ignora termos que não estão no índice
            }

            int totalDocs = index.getDocumentCount(); // total de documentos no índice
            int df = postings.size(); // número de documentos que contêm o termo

            double idf = Math.log((double) (totalDocs + 1) / (df + 1)) + 1.0; // cálculo do IDF com suavização  

            // calcula a pontuação TF-IDF pra cada documento que contém o termo
            for (Posting posting : postings) {
                int docLength = index.getDocumentLength(posting.docId()); // tamanho do documento

                if (docLength <= 0) {
                    continue; // ignora documentos com tamanho inválido
                }

                // frequência do termo normalizada pelo tamanho do documento
                double tf = (double) posting.termFrequency() / docLength;
                
                // acumula a pontuação TF-IDF no mapa de scores
                scores.merge(posting.docId(), tf * idf, Double::sum);
            }
        }

        return scores;  
    }
}
