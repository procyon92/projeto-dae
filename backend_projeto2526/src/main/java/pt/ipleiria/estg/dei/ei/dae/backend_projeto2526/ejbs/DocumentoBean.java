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
import java.io.File;
import java.nio.file.Path;

@Stateless
public class DocumentoBean {

    @PersistenceContext
    private EntityManager em;

    @Resource
    private SessionContext sessionContext;

    // Configuração da diretoria de Uploads (Mantido igual)
    private static final String UPLOAD_DIR;
    static {
        String envPath = System.getenv("PROJETO_UPLOADS");
        if (envPath != null && !envPath.isBlank()) {
            UPLOAD_DIR = envPath;
        } else {
            String dir = System.getProperty("jboss.server.data.dir");
            if (dir == null) dir = System.getProperty("user.home");
            UPLOAD_DIR = dir + File.separator + "uploads";
        }
        System.out.println(">>> PASTA DE UPLOADS: " + UPLOAD_DIR);
    }

    // --- ASSINATURA ALTERADA: Adicionei 'roleLogado' ---
    public void create(InputStream fileContent, String filename, String mimeType, Long publicationId, String usernameLogado, String roleLogado)
            throws IOException, IllegalArgumentException {

        System.out.println("--- DEBUG UPLOAD ---");
        System.out.println("User: " + usernameLogado + " | Role: " + roleLogado);

        // 1. Validar se a Publicação existe
        Publicacao publicacao = em.find(Publicacao.class, publicationId);
        if (publicacao == null) {
            throw new IllegalArgumentException("Publicação " + publicationId + " não encontrada.");
        }

        // 2. LÓGICA DE SEGURANÇA (Igual ao PublicacaoBean)
        // Verificar se é Autor
        boolean isAutor = publicacao.getAutores().stream()
                .anyMatch(u -> u.getUsername().equals(usernameLogado));

        // Verificar se é Gestor (Baseado na String recebida do Service)
        boolean isGestor = "Administrador".equalsIgnoreCase(roleLogado) ||
                "Responsavel".equalsIgnoreCase(roleLogado);

        System.out.println("isAutor: " + isAutor + " | isGestor: " + isGestor);

        // Bloqueio
        if (!isAutor && !isGestor) {
            throw new SecurityException("Permissão negada: Apenas autores ou administradores podem adicionar documentos.");
        }

        // 3. Preparar o Sistema de Ficheiros
        Path folderPath = java.nio.file.Paths.get(UPLOAD_DIR);
        String uniqueFilename = UUID.randomUUID().toString() + "_" + filename;
        Path filePath = folderPath.resolve(uniqueFilename);

        try {
            if (!Files.exists(folderPath)) {
                Files.createDirectories(folderPath);
            }
            Files.copy(fileContent, filePath, StandardCopyOption.REPLACE_EXISTING);
            System.out.println(">>> Ficheiro gravado em: " + filePath.toString());

        } catch (IOException e) {
            System.err.println("ERRO CRÍTICO DE I/O: " + e.getMessage());
            throw new jakarta.ejb.EJBException("Erro de I/O no servidor.", e);
        }

        // 4. Gravar na BD
        Documento documento = new Documento(filename, filePath.toString(), mimeType, publicacao);

        // AQUI ESTÁ O SEGREDO
        publicacao.addDocument(documento);

        em.merge(publicacao);
    }

    // --- RESTANTE CÓDIGO MANTIDO (find, download, delete) ---
    public void updatePublicacaoSummary(Long documentoId, String summary) {
        Documento doc = em.find(Documento.class, documentoId);
        if (doc != null && doc.getPublicacao() != null) {
            doc.getPublicacao().setResumo(summary);
            em.merge(doc.getPublicacao());
        }
    }

    public Documento find(Long id) {
        return em.find(Documento.class, id);
    }

    public Documento findForDownload(Long id) throws SecurityException {
        Documento documento = em.find(Documento.class, id);
        if (documento == null) return null;

        String usernameLogado = sessionContext.getCallerPrincipal().getName();
        if (usernameLogado == null) throw new SecurityException("Autenticação necessária.");

        Publicacao publicacao = documento.getPublicacao();
        if (publicacao.isConfidencial()) {
            boolean isAdmin = sessionContext.isCallerInRole("Administrator") || sessionContext.isCallerInRole("Responsavel");
            boolean isAutor = publicacao.getAutores().stream().anyMatch(u -> u.getUsername().equals(usernameLogado));

            if (!isAdmin && !isAutor) {
                throw new SecurityException("Documento confidencial.");
            }
        }
        return documento;
    }

    public void delete(Long id) {
        Documento documento = em.find(Documento.class, id);
        if (documento == null) throw new IllegalArgumentException("Documento não encontrado.");

        try {
            if (documento.getFilepath() != null) {
                Files.deleteIfExists(Paths.get(documento.getFilepath()));
            }
        } catch (IOException e) {
            System.err.println("Erro ao apagar ficheiro físico: " + e.getMessage());
        }

        Publicacao publicacao = documento.getPublicacao();
        if (publicacao != null) {
            publicacao.removeDocument(documento);
            documento.setPublicacao(null);
            em.merge(publicacao);
        } else {
            em.remove(documento);
        }
    }
}