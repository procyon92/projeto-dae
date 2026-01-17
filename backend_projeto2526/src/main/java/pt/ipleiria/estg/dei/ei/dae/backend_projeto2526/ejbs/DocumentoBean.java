package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.annotation.Resource;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Documento;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publicacao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Stateless
public class DocumentoBean {

    @PersistenceContext
    private EntityManager em;

    @Resource
    private SessionContext sessionContext;

    // NOTA TÉCNICA: Em ambiente real, isto estaria numa variável de ambiente.
    // Para o projeto, vamos usar uma pasta na tua diretoria de utilizador para evitar erros de permissão.
    private static final String UPLOAD_DIR = System.getProperty("user.home") + "/academics/uploads";

    public void create(InputStream fileContent, String filename, String mimeType, Long publicationId)
            throws IOException, IllegalArgumentException {

        // 1. Validar se a Publicação existe (Regra de Integridade)
        Publicacao publicacao = em.find(Publicacao.class, publicationId);
        if (publicacao == null) {
            throw new IllegalArgumentException("Publicação com ID " + publicationId + " não encontrada.");
        }

        String usernameLogado = sessionContext.getCallerPrincipal().getName();

        // Verifica se é Autor
        boolean isAutor = publicacao.getAutores().stream()
                .anyMatch(u -> u.getUsername().equals(usernameLogado));

        if (!isAutor) {
            throw new SecurityException("Permissão negada: Apenas autores podem adicionar documentos a esta publicação.");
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
        Documento documento = new Documento(filename, filePath.toString(), mimeType, publicacao);
        publicacao.addDocument(documento); // O método helper que criámos na entidade
        em.merge(publicacao); // O CascadeType.ALL vai persistir o documento automaticamente
    }

    public Documento find(Long id) {
        return em.find(Documento.class, id);
    }

    public Documento findForDownload(Long id) throws SecurityException {
        Documento documento = em.find(Documento.class, id);

        if (documento == null) {
            return null;
        }

        String usernameLogado = sessionContext.getCallerPrincipal().getName();
        if (usernameLogado == null) {
            throw new SecurityException("Precisa de estar autenticado para descarregar ficheiros.");
        }

        // 2. Verificar Confidencialidade
        Publicacao publicacao = documento.getPublicacao();
        if (publicacao.isConfidencial()) {
            boolean isAdmin = sessionContext.isCallerInRole("Administrator") || sessionContext.isCallerInRole("Responsavel");
            boolean isAutor = publicacao.getAutores().stream().anyMatch(u -> u.getUsername().equals(usernameLogado));

            if (!isAdmin && !isAutor) {
                throw new SecurityException("Este documento pertence a uma publicação confidencial.");
            }
        }
        // Se a publicação for pública, qualquer utilizador autenticado passa aqui.
        return documento;
    }

    public void delete(Long id) {
        Documento documento = em.find(Documento.class, id);
        if (documento == null) {
            throw new IllegalArgumentException("Documento não encontrado com o ID: " + id);
        }

        String usernameLogado = sessionContext.getCallerPrincipal().getName();
        boolean isAdmin = sessionContext.isCallerInRole("Administrator");

        boolean isAutor = documento.getPublicacao().getAutores().stream()
                .anyMatch(u -> u.getUsername().equals(usernameLogado));

        if (!isAdmin && !isAutor) {
            throw new SecurityException("Permissão negada: Não é o autor do documento nem Administrador.");
        }

        // 1. Apagar o Ficheiro Físico do Disco
        try {
            java.nio.file.Path path = java.nio.file.Paths.get(documento.getFilepath());
            java.nio.file.Files.deleteIfExists(path);
        } catch (IOException e) {
            // Logar o erro, mas não impedir a remoção da BD (ou impedir, depende da tua regra de negócio)
            System.err.println("AVISO: Não foi possível apagar o ficheiro físico: " + documento.getFilepath());
            e.printStackTrace();
        }

        // 2. Garantir integridade da relação (JPA)
        // Se o documento tem uma publicação pai, usamos o método helper para desvincular
        if (documento.getPublicacao() != null) {
            documento.getPublicacao().removeDocument(documento);

            // Dica: Como tens orphanRemoval=true na Publicacao, ao removeres da lista,
            // o JPA vai apagar o registo da BD automaticamente no final da transação.
            // Mas para sermos explícitos e claros, podemos chamar o remove.
            em.merge(documento.getPublicacao());
        } else {
            // Caso de segurança (se por acaso existisse um documento sem pai)
            em.remove(documento);
        }
    }
}