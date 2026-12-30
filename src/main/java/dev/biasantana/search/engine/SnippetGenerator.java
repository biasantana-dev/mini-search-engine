package dev.biasantana.search.engine;

import java.util.List;
import java.util.Locale;

public class SnippetGenerator {
    private static final int DEFAULT_RADIUS = 50;
    private final int radius;

    // construtor padrão pra chamar outro construtor e passar o defaultRadius
    public SnippetGenerator() {
        this(DEFAULT_RADIUS); // reaproveita validação e atribuição do outro construtor
    }

    public SnippetGenerator(int radius) {
        if (radius <= 0) {
            throw new IllegalArgumentException("O raio deve ser maior que zero.");
        }

        // inicializa o raio
        this.radius = radius;
    }

    // método pra gerar o snippet e garantir uma prévia não vazia e lançar exceção caso o conteúdo e o título sejam nulos ou vazios
    public String generateSnippet(String content, String title, List<String> queryTerms) {

        // escolhe a fonte de texto a ser usada pra gerar o snippet
        String sourceText = (content != null && !content.isBlank()) ? content : title;

        // verifica se a fonte de texto é nula ou vazia
        if (sourceText == null || sourceText.isBlank()) {
            throw new IllegalArgumentException("O conteúdo e o título não podem ser nulos ou vazios.");
        }

        if (sourceText.length() <= (long) radius * 2) {
            return sourceText.strip();
        }

        // inicializa a variável pra armazenar a posição da primeira ocorrência do termo da consulta
        int firstOccurrence = Integer.MAX_VALUE;

        // variavel pra guardar o comprimento do termo vencedor, começando com 0
        int winningTermLength = 0;

        // verifica se a lista de termos da consulta não é nula
        if (queryTerms != null) {
            String normalizedSource = sourceText.toLowerCase(Locale.ROOT);

            // percorre cada termo da consulta
            for (String term : queryTerms) {
                if (term == null || term.isBlank()) {
                    continue;
                }

                // variavel pra guardar o resultado de converter o termo atual pra minusculo com locale ROOT
                String normalizedTerm = term.toLowerCase(Locale.ROOT);

                // encontra a posição da primeira ocorrência do termo no texto normalizado
                int occurrence = normalizedSource.indexOf(normalizedTerm);

                // atualiza a posição da primeira ocorrência se for menor que a posição atual
                if (occurrence != -1 && occurrence < firstOccurrence) {
                    firstOccurrence = occurrence;
                    winningTermLength = normalizedTerm.length();
                }
            }
        }

        int start;
        int end;

        // se a posição encontrada for diferente de Integer.MAX_VALUE
        if (firstOccurrence != Integer.MAX_VALUE) {

            // calcula o início e o fim do snippet com base no raio
            start = Math.max(0, firstOccurrence - radius);
            end = Math.min(sourceText.length(), firstOccurrence + winningTermLength + radius);
        } else {

            // se nenhum termo da consulta for encontrado, retorna um snippet do início do texto
            start = 0;
            end = Math.min(sourceText.length(), radius * 2);
        }

        String snippet = sourceText.substring(start, end).strip();

        if (start > 0) {
            snippet = "..." + snippet;
        }

        if (end < sourceText.length()) {
            snippet = snippet + "...";
        }

        return snippet;
    }
}
