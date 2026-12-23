package dev.biasantana.search.analyzer;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TextAnalyzer {
   // normaliza o texto removendo acentos e convertendo para minúsculas
   private static final Set<String> STOPWORDS = Set.of(
      "a", "o", "os", "as", "de", "da", "do", "dos", "das", 
      "e", "em", "no", "na", "nos", "nas", "para", "por",
      "com", "um", "uma", "que", "se", "como", "mais"
   );

   public List<String> tokenize(String text) {
      if (text == null || text.isBlank()) {
         return List.of();
      }

      String withoutAccents = Normalizer.normalize(text, Normalizer.Form.NFD)
         .replaceAll("\\p{M}", "")
         .toLowerCase(Locale.ROOT); // remove acentos e converte para minúsculas

      return Arrays.stream(withoutAccents.split("[^a-z0-9]+")) // divide o texto em tokens usando regex pra separar por caracteres nao alfanuméricos
         .filter(token -> token.length() >= 2) // filtra tokens com menos de 2 caracteres
         .filter(token -> !STOPWORDS.contains((token))) // filtra stopwords
         .toList(); // retorna a lista de tokens
   };
}
