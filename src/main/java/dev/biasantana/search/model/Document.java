package dev.biasantana.search.model;

public record Document(int id, String title, String content, String path) {
    // construtor compacto
    public Document {
        // validações
        if (id < 1) {
            throw new IllegalArgumentException("id deve ser maior que 0");
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title não pode ser nulo ou em branco");
        }

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("content não pode ser nulo ou em branco");
        }

        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("path não pode ser nulo ou em branco");
        }


        // normalização de strings - strip() remove espaços em branco no início e no fim da string
        title = title.strip(); 
        path = path.strip();
    }
}
