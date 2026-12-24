package dev.biasantana.search.analyzer;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public class TextAnalyzer {
    // Set é uma coleção que não permite elementos duplicados
    private static final Set<String> STOPWORDS = Set.of(
            // palavras comuns em português que não agregam valor a busca, todas são minúsculas e sem acentos
            "a", "o", "os", "as", "aos", "ao", "ou", "de", "da", "do", "dos", "das",
            "e", "em", "no", "na", "nos", "nas", "mas", "para", "por",
            "com", "um", "uma", "que", "se", "como", "mais", "nao", "sao", "foi", "tem", "ate", "ja", "sem",
            "sobre", "entre", "uns", "umas");

    /*
        * final significa que a variável não pode ser reatribuída, é uma constante
        * Pattern é uma classe usada pra compilar expressões regulares e validar/buscar textos
        * o nome da classe em maiusculo é pra indicar que é uma constante, e não uma variável
    */
    private static final Pattern ACCENT_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern TOKEN_SEPARATOR = Pattern.compile("[^a-z0-9]+");

    /*     
        * recebe uma string e retorna uma lista imutavel
        * tokeniza o texto, removendo acentos, convertendo pra minúsculas, filtrando 
        * tokens curtos e stopwords
    */
    public List<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        /*
            * Normalizer é uma classe que pra transformar caracteres com acentos em caracteres sem acentos, por exemplo: á -> a
            * NFD é uma forma de de separar os caracteres acentuados emm dois caracteres,  por exemplo: á -> a + ́
        */
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);

        /* 
            * matcher() cria um objeto que vai procurar o padrão definido na constante ACCENT_MARKS no texto decomposed 
            * ACCENT_MARKS apaga todos as marcas de acento 
        */
        String normalized = ACCENT_MARKS.matcher(decomposed)
                .replaceAll("")
                .toLowerCase(Locale.ROOT);

        return Arrays.stream(TOKEN_SEPARATOR.split(normalized))
                .filter(token -> token.length() >= 2)
                .filter(token -> !STOPWORDS.contains(token))
                .toList(); // toList() cria uma lista imutável com os tokens filtrados
    }
}
