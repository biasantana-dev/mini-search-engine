package dev.biasantana.search.analyzer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class TextAnalyzerTest {    
    private final TextAnalyzer analyzer = new TextAnalyzer(); // instancia do analisador de texto que será testado

    @Test 
    @DisplayName("validar frase curta")
    void deveAnalisarFraseCurta() {
        // arrange 
        List<String> expected = List.of("teste", "conteudo"); 

        // act 
        List<String> actual = analyzer.tokenize("teste conteudo");

        // assert
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name ="entrada sem tokens válidos: \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = { " \t\n ", "!!! --- ...?", "de da do com para" })
    @DisplayName("deve retornar lista vazia para nulo, branco, pontuação ou stopwords")
    void deveRetornarListaVaziaParaEntradasSemTokensValidos(String input) {
        List<String> actual = analyzer.tokenize(input);

        assertEquals(List.of(), actual);
    }

    @ParameterizedTest(name = "variação da \"{0}\"")
    @ValueSource(strings = { "Reconciliação", "reconciliacao", "RECONCILIAÇÃO" })
    @DisplayName("deve normalizar acentos, cedilha e caixa alta")
    void deveNormalizarAcentosCedilhaECaixaAlta(String input) {
        List<String> actual = analyzer.tokenize(input);

        assertEquals(List.of("reconciliacao"), actual);
    }

    @Test 
    @DisplayName("deve normalizar frase com acento e pontuação")
    void deveNormalizarFraseComAcentoEPontuacao() {
        List<String> actual = analyzer.tokenize("Olá, mundo!");

        assertEquals(List.of("ola", "mundo"), actual);
    }

    @Test
    @DisplayName("deve remover acento já decomposto em Unicode")
    void deveRemoverAcentoDecompostoEmUnicode() {
        List<String> actual = analyzer.tokenize("cafe\u0301");

        assertEquals(List.of("cafe"), actual);
    }

    @Test
    @DisplayName("deve remover stopwords e tokens com menos de 2 caracteres")
    void deveRemoverStopwordsETokensCurtos() {
        List<String> actual = analyzer.tokenize("o gato e a bola no jardim");

        assertEquals(List.of("gato", "bola", "jardim"), actual);
    }

    @Test
    @DisplayName("deve separar tokens por pontuação e hífen descartando dígito único")
    void deveSepararPorPontuacaoEHifen() {
        List<String> actual = analyzer.tokenize("Java, Maven; JUnit-5!");

        assertEquals(List.of("java", "maven", "junit"), actual);
    }

    @Test
    @DisplayName("deve preservar tokens repetidos e a ordem original")
    void deveManterTokensRepetidosEOrdem() {
        List<String> actual = analyzer.tokenize("java Java JAVA");

        assertEquals(List.of("java", "java", "java"), actual);
    }

    @Test
    @DisplayName("deve preservar números com dois ou mais dígitos")
    void devePreservarNumerosComDoisOuMaisDigitos() {
        List<String> actual = analyzer.tokenize("HTTP 200 e Java 21");

        assertEquals(List.of("http", "200", "java", "21"), actual);
    }
}
