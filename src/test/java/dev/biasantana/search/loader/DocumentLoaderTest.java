package dev.biasantana.search.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;

import dev.biasantana.search.model.Document;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir; // importação para criar um diretório temporário para os testes

class DocumentLoaderTest {
   private DocumentLoader documentLoader;

   // configuração inicial antes de cada teste
   @BeforeEach
   void setUp() {
    documentLoader = new DocumentLoader();
   }

   @Test 
   @DisplayName("deve rejeitar entradas inválidas")
    void testLoadFromDirectoryWithInvalidInput(@TempDir Path tempDir) throws IOException { 
         // testa com um caminho que não existe
        Path nonExistentPath = tempDir.resolve("nonexistent");
        assertThrows(IllegalArgumentException.class, () -> documentLoader.loadFromDirectory(nonExistentPath));

        // caminho existe, masm aponta pra um arquivo em vez de um diretório
        Path filePath = tempDir.resolve("file.txt");
        Files.writeString(filePath, "Conteúdo de teste");
        
         // testa com um caminho nulo
        assertThrows(IllegalArgumentException.class, () -> documentLoader.loadFromDirectory(null));

        // tenta carregar documentos de um caminho que é um arquivo, não um diretório
        assertThrows(IllegalArgumentException.class, () -> documentLoader.loadFromDirectory(filePath));
    }

    @Test 
    @DisplayName("pasta sem arquivos validos (espera uma lista vazia)")
    void testLoadFromDirectoryWithNoValidFiles(@TempDir Path tempDir) throws IOException {

        // cria pasta completamente vazia
        Path emptyDir = tempDir.resolve("emptyDir");
        Files.createDirectory(emptyDir);

        // cria pasta com arquivos que não são .txt
        Path dirWithInvalidFiles = tempDir.resolve("invalidFiles");
        Files.createDirectory(dirWithInvalidFiles);

        Path invalidFile1 = dirWithInvalidFiles.resolve("notas.txt");
        Files.createDirectory(invalidFile1); // cria um diretório com o nome de arquivo inválido
        
        dirWithInvalidFiles.resolve("file1.doc").toFile().createNewFile();
        dirWithInvalidFiles.resolve("file2.pdf").toFile().createNewFile();
        dirWithInvalidFiles.resolve("file3.jpg").toFile().createNewFile();
        Path blankTextFile = dirWithInvalidFiles.resolve("espacos.txt");
        Files.writeString(blankTextFile, " \n  ");
        dirWithInvalidFiles.resolve(".md").toFile().createNewFile();
        dirWithInvalidFiles.resolve("file4").toFile().createNewFile(); // arquivo sem extensão
        dirWithInvalidFiles.resolve("# file.bin").toFile().createNewFile(); // nome com espaço e extensão não suportada

        // tenta carregar documentos de uma pasta vazia
        assertEquals(0, documentLoader.loadFromDirectory(emptyDir).size());

        // tenta carregar documentos de uma pasta com arquivos inválidos
        assertEquals(0, documentLoader.loadFromDirectory(dirWithInvalidFiles).size());
    }


    @Test
    @DisplayName("carregamento completo de documentos válidos")
    void testLoadFromDirectoryWithValidFiles(@TempDir Path tempDir) throws IOException {
        // cria arquivos válidos na raiz do diretório temporário
        Path validTxtFile = tempDir.resolve("documento1.txt");
        Files.writeString(validTxtFile, "Conteúdo do documento 1");

        Path validMdFile = tempDir.resolve("documento2.md");
        Files.writeString(validMdFile, "# Título do Documento 2\nConteúdo do documento 2");

        Path validMdFileUpperCase = tempDir.resolve("documento3.MD");
        Files.writeString(validMdFileUpperCase, "# Título do Documento 3\nConteúdo do documento 3");

        // cria arquivo ignorado 
        Path ignoredFile = tempDir.resolve("documento4.doc");
        Files.writeString(ignoredFile, "Conteúdo do documento 4");
        
        // cria arquivo vazio 
        Path emptyFile = tempDir.resolve("documento5.txt");
        Files.writeString(emptyFile, "");

        // cria arquivo em uma subpasta
        Path subDir = tempDir.resolve("subpasta");
        Files.createDirectory(subDir);
        Path validTxtFileInSubDir = subDir.resolve("documento4.txt");
        Files.writeString(validTxtFileInSubDir, "Conteúdo do documento 4");

        // guardar o retorno numa lista
        List<Document> documents = documentLoader.loadFromDirectory(tempDir);
     
        // verifica se o número de documentos carregados é o esperado (4 documentos válidos)
        assertEquals(4, documents.size());
         
        // indice 0
        assertEquals(1, documents.get(0).id());
        assertEquals("documento1", documents.get(0).title());
        assertEquals("Conteúdo do documento 1", documents.get(0).content());
        assertEquals("documento1.txt", documents.get(0).path());

        // indice 1
        assertEquals(2, documents.get(1).id());
        assertEquals("Título do Documento 2", documents.get(1).title());
        assertEquals("# Título do Documento 2\nConteúdo do documento 2", documents.get(1).content());
        assertEquals("documento2.md", documents.get(1).path());

        // indice 2
        assertEquals(3, documents.get(2).id());
        assertEquals("Título do Documento 3", documents.get(2).title());
        assertEquals("# Título do Documento 3\nConteúdo do documento 3", documents.get(2).content());
        assertEquals("documento3.MD", documents.get(2).path());

        // indice 3
        assertEquals(4, documents.get(3).id());
        assertEquals("documento4", documents.get(3).title());
        assertEquals("Conteúdo do documento 4", documents.get(3).content());
        assertEquals("subpasta/documento4.txt", documents.get(3).path());
    }

    // extração de titulos 
    @Test 
    @DisplayName("extração de títulos de arquivos com diferentes formatos")
    void testExtractTitleFromContent(@TempDir Path tempDir) throws IOException {
        // titulo txt comum e com mais de um ponto .
        Path txtDoubleDot = tempDir.resolve("meu.resumo.txt");
        Files.writeString(txtDoubleDot, "Conteúdo do documento");

        // titulo md com espaços e caracteres especiais
        Path mdSpaces = tempDir.resolve("espacos.md");
        Files.writeString(mdSpaces, "\n    # Título com Espaços\nCorpo");
        
        // md sem cabeçalho h1 (#)
        Path mdNoHeader = tempDir.resolve("notas.md");
        Files.writeString(mdNoHeader, "Corpo do documento sem cabeçalho");
        
        // md com # e sem texto
        Path mdOnlyHeader = tempDir.resolve("corpo.md");
        Files.writeString(mdOnlyHeader, "#    \nCorpo.md");

        // arquivo só com extensão e sem nome
        Path mdOnlyExtension = tempDir.resolve(".txt");
        Files.writeString(mdOnlyExtension, "Conteúdo do documento sem nome");

        List<Document> documents = documentLoader.loadFromDirectory(tempDir);

        assertEquals(5, documents.size());
        
        assertEquals(".txt", documents.get(0).title());
        assertEquals("corpo", documents.get(1).title());
        assertEquals("Título com Espaços", documents.get(2).title());
        assertEquals("meu.resumo", documents.get(3).title());
        assertEquals("notas", documents.get(4).title());
    }   
}
