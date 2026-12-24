package dev.biasantana.search.model;

// docId é qual documento contém o termo, termFrequency é a quantas vezes aquele termo aparece naquele documento
public record Posting(int docId, int termFrequency) { 
   // construtor compacto
   public Posting {
      // validações
      if (docId < 1) {
         throw new IllegalArgumentException("docId deve ser maior que 0");
      }

      if (termFrequency < 1) {
         throw new IllegalArgumentException("termFrequency deve ser maior que 0");
      }
   }
}
