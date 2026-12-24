package dev.biasantana.search.index;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import dev.biasantana.search.analyzer.TextAnalyzer;
import dev.biasantana.search.model.Document;
import dev.biasantana.search.model.Posting;

class InvertedIndexTest {
    private InvertedIndex invertedIndex;

    // Configuração inicial antes de cada teste
    @BeforeEach
    void setUp() {
        TextAnalyzer analyzer = new TextAnalyzer();
        invertedIndex = new InvertedIndex(analyzer);
    }

    @Test
    @DisplayName("deve retornar valores zerados e Optional vazio quando o índice estiver vazio")
    void deveRetornarEstadoInicialQuandoIndiceEstiverVazio() {

        assertEquals(0, invertedIndex.getDocumentCount());
        assertEquals(0, invertedIndex.getDocumentLength(1));
        assertEquals(0.0, invertedIndex.getAverageDocumentLength(), 0.0001);
        assertEquals(Optional.empty(), invertedIndex.getDocument(1));
    }

    @Test 
    @DisplayName("deve rejeitar analyzer nulo")
    void deveRejeitarAnalyzerNuloAoCriar() {

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new InvertedIndex(null));

        assertTrue(exception.getMessage().contains("analyzer"));
    }

    @Test 
    @DisplayName("deve rejeitar indexDocument com documento nulo")
    void deveRejeitarIndexDocumentComDocumentoNulo() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> invertedIndex.indexDocument(null));

        assertTrue(exception.getMessage().contains("document"));
    }


    @Test
    @DisplayName("deve rejeitar indexDocument com id duplicado")
    void deveRejeitarIndexDocumentComIdDuplicado() {
        Document doc1 = new Document(1, "Primeiro documento", "Este é o conteúdo do primeiro documento.", "doc1.txt");
        invertedIndex.indexDocument(doc1);

        Document doc2 = new Document(1, "Documento duplicado", "Este é o conteúdo de um documento duplicado.", "doc2.txt");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> invertedIndex.indexDocument(doc2)); 

        assertEquals(1, invertedIndex.getDocumentCount());

        assertTrue(exception.getMessage().contains("id 1"));
    }
   

    @Test 
    @DisplayName("termo repetido no mesmo documento")
    void deveContarTermosRepetidosNoMesmoDocumento() {
        Document doc1 = new Document(1, "Ação e busca", "ação, ACAO e acao!", "doc1.txt");
        invertedIndex.indexDocument(doc1);

        List<Posting> postings = invertedIndex.getPostings("acao");

        assertEquals(1, postings.size());
        assertEquals(1, postings.get(0).docId());
        assertEquals(4, postings.get(0).termFrequency());
        assertEquals(5, invertedIndex.getDocumentLength(1));
    }

    @Test
    @DisplayName("mesmo termo em documentos diferentes")
    void deveContarTermosEmDocumentosDiferentes() {
        Document doc1 = new Document(1, "Java", "Java busca", "doc1.txt");
        invertedIndex.indexDocument(doc1);

        Document doc2 = new Document(2, "Busca", "Java indice", "doc2.txt");
        invertedIndex.indexDocument(doc2);

        List<Posting> postings = invertedIndex.getPostings("java");

        assertEquals(2, postings.size());
       
        assertTrue(postings.stream().anyMatch(p -> p.docId() == 1 && p.termFrequency() == 2));
        assertTrue(postings.stream().anyMatch(p -> p.docId() == 2 && p.termFrequency() == 1));

    }

    @Test
    @DisplayName("registrar documento sem tokens úteis com tamanho zero")
    void registraDocumentoSemTokensUteisComTamanhoZero () {
        Document doc1 = new Document(1, "de para com", "a e o !!! ...", "doc1.txt");
        invertedIndex.indexDocument(doc1);

        assertEquals(1, invertedIndex.getDocumentCount());
        assertEquals(0, invertedIndex.getDocumentLength(1));
        assertEquals(0.0, invertedIndex.getAverageDocumentLength(), 0.0001);
        assertTrue(invertedIndex.getPostings("de").isEmpty());
    }

    @Test
    @DisplayName("cálculo da média de tamanho de documentos com vírgula")
    void deveCalcularMediaDeTamanhoDeDocumentosComVirgula() {
        Document doc1 = new Document(1, "Java", "Java busca teste indice", "doc1.txt");
        invertedIndex.indexDocument(doc1);

        Document doc2 = new Document(2, "Cafe", "Codigo", "doc2.txt");
        invertedIndex.indexDocument(doc2);

        assertEquals(5, invertedIndex.getDocumentLength(1));
        assertEquals(2, invertedIndex.getDocumentLength(2));
        assertEquals(3.5, invertedIndex.getAverageDocumentLength(), 0.0001);
    }

    @DisplayName("getPostings deve retornar lista vazia")
    @ParameterizedTest(name = "termo: {0}")
    @NullAndEmptySource
    @ValueSource(strings = { "  ", "python", "Java"})
    void deveRetornarListaVazia(String term) {
        Document doc1 = new Document(1, "Java", "Java busca teste indice", "doc1.txt");
        invertedIndex.indexDocument(doc1);

        List<Posting> postings = invertedIndex.getPostings(term);

        assertTrue(postings.isEmpty());
    }

    @Test 
    @DisplayName("lista retornada por getPostings é imutável")
    void listaRetornadaEImutavel() {
        Document doc1 = new Document(1, "Java", "Java busca teste indice", "doc1.txt");
        invertedIndex.indexDocument(doc1);

        List<Posting> postings = invertedIndex.getPostings("java");


        assertTrue(!postings.isEmpty());
        
        assertThrows(UnsupportedOperationException.class, () -> postings.add(new Posting(2, 1)));
    }

    @Test
    @DisplayName("deve retornar documento existente e Optional vazio para inexistente")
    void deveRetornarDocumentoExistenteEOptionalVazioParaInexistente() {
        Document doc1 = new Document(1, "Java", "Java busca teste indice", "doc1.txt");
        invertedIndex.indexDocument(doc1);

        assertEquals(Optional.of(doc1), invertedIndex.getDocument(1));
        assertEquals(Optional.empty(), invertedIndex.getDocument(99));
    }
}