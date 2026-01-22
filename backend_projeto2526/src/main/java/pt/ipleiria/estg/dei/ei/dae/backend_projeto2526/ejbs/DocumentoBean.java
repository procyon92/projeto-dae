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

    // NOTA TÉCNICA: Em ambiente real, isto estaria numa variável de ambiente.
    // Para o projeto, vamos usar uma pasta na tua diretoria de utilizador para evitar erros de permissão.
    private static final String UPLOAD_DIR;

    static {
        // 1. Tenta ler a configuração do Docker (Environment Variable)
        // No docker-compose definimos: PROJETO_UPLOADS=/opt/jboss/wildfly/uploads
        String envPath = System.getenv("PROJETO_UPLOADS");

        if (envPath != null && !envPath.isBlank()) {
            UPLOAD_DIR = envPath;
        } else {
            // 2. Fallback (Para quando corres fora do Docker/Testes)
            String dir = System.getProperty("jboss.server.data.dir");
            if (dir == null) {
                dir = System.getProperty("user.home");
            }
            UPLOAD_DIR = dir + File.separator + "uploads";
        }

        System.out.println(">>> PASTA DE UPLOADS CONFIGURADA PARA: " + UPLOAD_DIR);
    }

    public void create(InputStream fileContent, String filename, String mimeType, Long publicationId, String usernameLogado)
            throws IOException, IllegalArgumentException {

        System.out.println("--- DEBUG UPLOAD ---");
        System.out.println("ID Publicação: " + publicationId);

        // 1. Validar se a Publicação existe
        Publicacao publicacao = em.find(Publicacao.class, publicationId);
        if (publicacao == null) {
            throw new IllegalArgumentException("Publicação com ID " + publicationId + " não encontrada.");
        }

        System.out.println("Username recebido manualmente: " + usernameLogado);

        // Verifica se é Administrador (Verifica se o nome da role no web.xml é "Administrador")
        boolean isAdmin = sessionContext.isCallerInRole("Administrador");
        System.out.println("É Administrador? " + isAdmin);

        // QUEM SÃO OS AUTORES?
        System.out.println("Autores da Publicação:");
        for (var autor : publicacao.getAutores()) {
            System.out.println(" - " + autor.getUsername());
        }

        // Verifica se é Autor (Compara usernames: 'maria' == 'maria')
        boolean isAutor = publicacao.getAutores().stream()
                .anyMatch(u -> u.getUsername().equals(usernameLogado));
        System.out.println("Calculado isAutor: " + isAutor);

        // A Lógica: Se NÃO for Autor E NÃO for Admin, então proíbe.
        if (!isAutor && !isAdmin) {
            System.out.println(">>> BLOQUEADO: Lançando SecurityException");
            throw new SecurityException("Permissão negada: Apenas autores ou administradores podem adicionar documentos.");
        }

        System.out.println(">>> SUCESSO: A iniciar escrita do ficheiro no path: " + UPLOAD_DIR);
        // 2. Preparar o Sistema de Ficheiros
        Path folderPath = java.nio.file.Paths.get(UPLOAD_DIR);
        String uniqueFilename = UUID.randomUUID().toString() + "_" + filename;
        Path filePath = folderPath.resolve(uniqueFilename);

        try {
            // 3. Garantir que a diretoria existe (Cria se não existir)
            if (!Files.exists(folderPath)) {
                Files.createDirectories(folderPath);
                System.out.println(">>> Diretoria criada: " + folderPath.toString());
            }

            // 4. STREAMING: Escrever os dados no disco
            // Envolvido em Try-Catch para apanhar AccessDeniedException
            Files.copy(fileContent, filePath, StandardCopyOption.REPLACE_EXISTING);
            System.out.println(">>> Ficheiro escrito com sucesso em: " + filePath.toString());

        } catch (IOException e) {
            // CRÍTICO: Se der erro de disco/permissões, lançamos EJBException.
            // Isto força o Container a fazer ROLLBACK à BD (não grava nada).
            System.err.println("ERRO CRÍTICO DE I/O: " + e.getMessage());
            e.printStackTrace();
            throw new jakarta.ejb.EJBException("Erro ao gravar ficheiro no disco. Verifique as permissões do Docker.", e);
        }

        // 5. Atualizar a Base de Dados (Apenas Metadados)
        // Guardamos o caminho físico (filePath) e associamos à publicação
        Documento documento = new Documento(filename, filePath.toString(), mimeType, publicacao);
        publicacao.addDocument(documento); // O método helper que criámos na entidade
        em.merge(publicacao); // O CascadeType.ALL vai persistir o documento automaticamente
    }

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

        // 1. Apagar o Ficheiro Físico
        try {
            if (documento.getFilepath() != null) {
                Path path = java.nio.file.Paths.get(documento.getFilepath());
                boolean deleted = java.nio.file.Files.deleteIfExists(path);
                if (deleted) {
                    System.out.println("Ficheiro físico apagado: " + path);
                } else {
                    System.out.println("Ficheiro físico não existia (ignorado): " + path);
                }
            }
        } catch (IOException e) {
            System.err.println("AVISO: Erro ao apagar ficheiro físico (mas vou apagar da BD): " + e.getMessage());
        }

        // 2. Remover da Base de Dados (Gestão Bidirecional Robusta)
        Publicacao publicacao = documento.getPublicacao();

        if (publicacao != null) {
            // A. Remove da lista do pai (memória)
            publicacao.removeDocument(documento);

            // B. Anula a referência no filho (opcional, mas boa prática)
            documento.setPublicacao(null);

            // C. Grava o pai atualizado. O JPA deteta que o filho saiu da lista e faz o DELETE.
            em.merge(publicacao);
        } else {
            // Se for órfão (não deveria acontecer, mas defensive coding), remove direto.
            em.remove(documento);
        }
    }
}