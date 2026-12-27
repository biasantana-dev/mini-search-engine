package dev.biasantana.search.ranking;

import java.util.List;
import java.util.Map;

import dev.biasantana.search.index.InvertedIndex;

public interface RankingStrategy {  
    // método que calcula a pontuação dos documentos com base nos termos da consulta e no índice invertido
    Map<Integer, Double> score(List<String> queryTokens, InvertedIndex index);
}
