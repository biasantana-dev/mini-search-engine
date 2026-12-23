package dev.biasantana.search.model;

public record SearchResult(int docId, String title, double score, String snippet) {

}
