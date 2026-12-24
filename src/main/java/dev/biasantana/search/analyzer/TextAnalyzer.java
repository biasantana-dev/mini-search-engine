package dev.biasantana.search.analyzer;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public class TextAnalyzer {
    private static final Set<String> STOPWORDS = Set.of(
            "a", "o", "os", "as", "aos", "ao", "ou", "de", "da", "do", "dos", "das",
            "e", "em", "no", "na", "nos", "nas", "mas", "para", "por",
            "com", "um", "uma", "que", "se", "como", "mais", "nao", "sao", "foi", "tem", "ate", "ja", "sem",
            "sobre", "entre", "uns", "umas");

    private static final Pattern ACCENT_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern TOKEN_SEPARATOR = Pattern.compile("[^a-z0-9]+");

    // Tokeniza o texto, removendo acentos, convertendo pra minúsculas, filtrando
    // tokens curtos e stopwords
    public List<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        String normalized = ACCENT_MARKS.matcher(decomposed)
            .replaceAll("")
            .toLowerCase(Locale.ROOT);

        return Arrays.stream(TOKEN_SEPARATOR.split(normalized))
                .filter(token -> token.length() >= 2)
                .filter(token -> !STOPWORDS.contains(token))
                .toList();
    }
}
