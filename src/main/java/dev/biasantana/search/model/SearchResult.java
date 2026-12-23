package dev.biasantana.search.model;

public record SearchResult(int docId, String title, double score, String snippet) {
   // construtor compacto
   public SearchResult {
      if (docId < 1) {
         throw new IllegalArgumentException("docId deve ser maior que 0");
      }

      if (title == null || title.isBlank()) {
         throw new IllegalArgumentException("title não pode ser nulo ou em branco");
      }

      if (!Double.isFinite(score) || score < 0) {
         throw new IllegalArgumentException("score precisa ser finito e não negativo");
      }

      if (snippet == null || snippet.isBlank()) {
         throw new IllegalArgumentException("snippet não pode ser nulo ou em branco");
      }

      title = title.strip();
   }
}
