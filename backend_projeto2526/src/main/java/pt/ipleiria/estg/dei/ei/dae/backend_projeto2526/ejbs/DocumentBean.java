package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Documento;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publication;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Stateless
public class DocumentBean {

    @PersistenceContext
    private EntityManager em;

    // NOTA TÉCNICA: Em ambiente real, isto estaria numa variável de ambiente.
    // Para o projeto, vamos usar uma pasta na tua diretoria de utilizador para evitar erros de permissão.
    private static final String UPLOAD_DIR = System.getProperty("user.home") + "/academics/uploads";

    public void create(InputStream fileContent, String filename, String mimeType, Long publicationId)
            throws IOException, IllegalArgumentException {

        // 1. Validar se a Publicação existe (Regra de Integridade)
        Publication publication = em.find(Publication.class, publicationId);
        if (publication == null) {
            throw new IllegalArgumentException("Publicação com ID " + publicationId + " não encontrada.");
        }

        // 2. Preparar o Sistema de Ficheiros
        var folderPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(folderPath)) {
            // Cria a pasta se ela não existir (ex: C:/Users/Tu/academics/uploads)
            Files.createDirectories(folderPath);
        }

        // 3. Gerar um nome único (UUID) para evitar sobreposição de ficheiros
        // Exemplo: se o user envia "tese.pdf", nós guardamos como "550e8400-e29b..._tese.pdf"
        String uniqueFilename = UUID.randomUUID().toString() + "_" + filename;
        var filePath = folderPath.resolve(uniqueFilename);

        // 4. STREAMING: Escrever os dados no disco
        // Usamos o copy com REPLACE_EXISTING para garantir atomicidade
        Files.copy(fileContent, filePath, StandardCopyOption.REPLACE_EXISTING);

        // 5. Atualizar a Base de Dados (Apenas Metadados)
        // Guardamos o caminho físico (filePath) e associamos à publicação
        Documento documento = new Documento(filename, filePath.toString(), mimeType, publication);

        publication.addDocument(documento); // O método helper que criámos na entidade
        em.merge(publication); // O CascadeType.ALL vai persistir o documento automaticamente
    }

    public Documento find(Long id) {
        return em.find(Documento.class, id);
    }
}