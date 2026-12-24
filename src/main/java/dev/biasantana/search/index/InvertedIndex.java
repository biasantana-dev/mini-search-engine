package dev.biasantana.search.index;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dev.biasantana.search.analyzer.TextAnalyzer;
import dev.biasantana.search.model.Document;
import dev.biasantana.search.model.Posting;

public class InvertedIndex {
    private final TextAnalyzer analyzer;

    // Armazena os documentos indexados, onde a chave é o docId e o valor é o objeto Document correspondente
    private final Map<Integer, Document> documents = new HashMap<>(); 

    private final Map<Integer, Integer> docLengths = new HashMap<>();

    // Armazena o índice invertido, onde a chave é o termo e o valor é uma lista de Postings (docId e termFrequency)
    private final Map<String, List<Posting>> index = new HashMap<>(); 
    private long totalTokens = 0;

    // Construtor que recebe um TextAnalyzer como parâmetro pra analisar os documentos
    public InvertedIndex(TextAnalyzer analyzer) {
        if (analyzer == null) {
            throw new IllegalArgumentException("analyzer não pode ser nulo");
        }

        this.analyzer = analyzer;
    }

    // metodo para adicionar um documento ao índice invertido
    public void indexDocument(Document document) {
        // validações
        if (document == null) {
            throw new IllegalArgumentException("document não pode ser nulo");
        }

        if (documents.containsKey(document.id())) {
            throw new IllegalArgumentException("documento com id " + document.id() + " já está indexado");
        }

        // tokeniza o conteúdo do documento usando o TextAnalyzer title + " " + content
        List<String> tokens = analyzer.tokenize(document.title() + " " + document.content());

        // conta a frequência de cada termo no documento
        Map<String, Integer> freq = new HashMap<>();
        for (String token : tokens) {
            freq.put(token, freq.getOrDefault(token, 0) + 1);
        }

        // itera sobre cada termo e sua frequência no documento
        for (Map.Entry<String, Integer> entry : freq.entrySet()) {
            String term = entry.getKey();
            int termFreq = entry.getValue();

            List<Posting> postings = index.get(term);

            // verifica se a lista no index é null, se for cria uma nova lista
            if (postings == null) {
                postings = new ArrayList<>();
                index.put(term, postings);
            }

            // adiciona o Posting (docId e termFrequency) na lista do índice invertido
            postings.add(new Posting(document.id(), termFreq));
        }

        // atualiza metadados 
        documents.put(document.id(), document);
        docLengths.put(document.id(), tokens.size());
        totalTokens += tokens.size();
    }

    // metodo pra obter os postings de um termo especifico, o termo esperado já vem normalizado
    public List<Posting> getPostings(String term) {
        List<Posting> postings = index.get(term);

        if (postings == null || postings.isEmpty()) {
            return List.of(); 
        }
            
        return List.copyOf(postings);
    
    }

    // metodo que devolve o documento pelo id, caso não exista devolve um Optional vazio
    public Optional<Document> getDocument(int docId) {
        // embrulha o resultado pra que o id inexistente não devolva null solto
        return Optional.ofNullable(documents.get(docId));
        
    }

    // metodo devolve o total de documentos indexados 
    public int getDocumentCount() {
        return documents.size();
    }

    // metodo devolve o tamanho em tokens daquele documento, caso não exista devolve 0
    public int getDocumentLength(int docId) {
        return docLengths.getOrDefault(docId, 0);
    }

    // calcula tamanho médio dos documentos, caso não tenha documentos indexados devolve 0.0, caso contrario divide totalTokens pela quantidade de documentos em decimal 
    public double getAverageDocumentLength() {
        if (documents.isEmpty()) {
            return 0.0;
        } 
            
        return (double) totalTokens / documents.size();
    }
}
