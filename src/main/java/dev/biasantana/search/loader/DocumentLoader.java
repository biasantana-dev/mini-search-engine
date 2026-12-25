package dev.biasantana.search.loader;

import java.io.IOException; // IOException é lançada quando ocorre um erro de entrada/saída (I/O), como falha ao ler um arquivo
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path; // Path representa um caminho no sistema de arquivos
import java.util.ArrayList;
import java.util.List;
import java.util.Locale; // Locale é usado pra definir a localidade ao converter strings pra minúsculas
import java.util.stream.Stream;

import dev.biasantana.search.model.Document;

public class DocumentLoader {
    public List<Document> loadFromDirectory(Path directory) throws IOException {
        if (directory == null || !Files.exists(directory) || !Files.isDirectory(directory)) {
            throw new IllegalArgumentException("O caminho fornecido não é um diretório válido: " + directory);
        }

        ArrayList<Document> documents = new ArrayList<>();
        int docId = 1; // inicia o docId em 1, incrementando pra cada documento carregado
        List<Path> files; // lista de arquivos encontrados no diretório e subdiretórios

        // percorre todos os arquivos no diretório e subdiretórios, filtrando apenas arquivos suportados
        try (Stream<Path> path = Files.walk(directory)) {
            files = path.filter(this::isSupportedFile).sorted().toList();
        }

        for (Path file : files) {

            String content = Files.readString(file, StandardCharsets.UTF_8);
            if (content.isBlank()) {
                continue; // pula arquivos vazios
            }

            String title = extractTitle(file, content); // extrai o título do arquivo

            Path relativePath = directory.relativize(file);

            // adiciona o documento a lista, incrementando o docId e substituindo barras invertidas por barras normais no caminho relativo
            documents.add(new Document(docId++, title, content, relativePath.toString().replace("\\", "/"))); 
        }

        return documents;
    }

    private boolean isSupportedFile(Path path) {
        if (!Files.isRegularFile(path)) {
            return false;
        }

        String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT); // getFileName pega só o nome final do arquivo

        return fileName.endsWith(".txt") || fileName.endsWith(".md");
    }

    private String extractTitle(Path file, String content) {
        String fileName = file.getFileName().toString();

        if (fileName.toLowerCase(Locale.ROOT).endsWith(".md")) {
            for (String line : content.lines().toList()) {
                String trimmed = line.trim();

                if (trimmed.isBlank()) {
                    continue;
                }

                if (trimmed.startsWith("# ")) {
                    return trimmed.substring(2).trim(); // o 2 corta fora o "# " do começo
                }

                break;
            }
        }

        int dotIndex = fileName.lastIndexOf("."); // encontra a posição do último ponto no nome do arquivo

        if (dotIndex > 0) {
            return fileName.substring(0, dotIndex); // retorna o nome do arquivo sem a extensão
        } else {
            return fileName;
        }
    }
}
