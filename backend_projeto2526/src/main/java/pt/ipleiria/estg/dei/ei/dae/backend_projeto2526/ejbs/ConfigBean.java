package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.TipoPublicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;

import java.io.InputStream; // Necessário para ler o recurso
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;

@Startup
@Singleton
public class ConfigBean {

    private static final Logger logger = Logger.getLogger(ConfigBean.class.getName());

    @Inject
    private UserBean userBean;

    @Inject
    private PublicacaoBean publicacaoBean;

    @Inject
    private EmailBean emailBean;

    @Inject
    private TagBean tagBean;

    @Inject
    private RatingBean ratingBean;

    @Inject
    private ComentarioBean comentarioBean;

    @PostConstruct
    public void populateDB() {
        logger.info("Initializing DB with sample data...");

        // 1. Criar Administrador
        try {
            userBean.create("admin", "123", "Administrador Principal", "admin@academics.pt", "Administrador");
            // Tenta adicionar a foto logo após criar (ou se já existir)
            seedPhoto("admin", "admin_avatar.jpg");
        } catch (MyEntityExistsException e) {
            logger.warning("Admin user already exists.");
            seedPhoto("admin", "admin_avatar.jpg"); // Garante a foto mesmo que o user já exista
        } catch (Exception e) {
            logger.severe("Error creating admin: " + e.getMessage());
        }

        // 2. Criar Colaborador
        try {
            userBean.create("joao", "123", "João Colaborador", "joao@academics.pt", "Colaborador");
            seedPhoto("joao", "joao_avatar.jpeg");
        } catch (MyEntityExistsException e) {
            seedPhoto("joao", "joao_avatar.jpeg");
        } catch (Exception e) {
            logger.severe("Error creating colaborador: " + e.getMessage());
        }

        // 3. Criar Responsável
        try {
            userBean.create("maria", "123", "Maria Responsável", "maria@academics.pt", "Responsavel");
            seedPhoto("maria", "maria_avatar.jpg");
        } catch (MyEntityExistsException e) {
            seedPhoto("maria", "maria_avatar.jpg");
        } catch (Exception e) {
            logger.severe("Error creating responsavel: " + e.getMessage());
        }

        // Outro Responsável (sem foto definida, vai ficar com as iniciais)
        try {
            userBean.create("maria2", "123", "Maria2 Responsável", "maria2@academics.pt", "Responsavel");
        } catch (Exception e) {
            // Ignorar duplicados
        }

        // --- PUBLICAÇÕES ---
        try {
            List<String> stringsPubA = new ArrayList<>();
            stringsPubA.add("Java");
            stringsPubA.add("Jakarta");
            stringsPubA.add("Docker");
            
            publicacaoBean.create(
                    "Primeiro Artigo DAE",
                    "2024-01-16",
                    TipoPublicacao.ARTIGO_CIENTIFICO,
                    "Resumo do primeiro artigo científico criado no arranque.",
                    stringsPubA,
                    false,
                    "joao",
                    "Informatica"
            );

            List<String> stringsPubC = new ArrayList<>();
            stringsPubC.add("Java");
            stringsPubC.add("Jakarta");
            
            publicacaoBean.create(
                    "Segundo Artigo DAE",
                    "2024-01-17",
                    TipoPublicacao.ARTIGO_CIENTIFICO,
                    "Resumo do primeiro artigo científico criado no arranque.",
                    stringsPubC,
                    false,
                    "maria",
                    "Informatica"
            );

            List<String> stringsPubB = new ArrayList<>();
            stringsPubB.add("Segredo");
            stringsPubB.add("DAE");

            publicacaoBean.create(
                    "Relatório Confidencial",
                    "2024-01-15",
                    TipoPublicacao.RELATORIO_TECNICO,
                    "Este conteúdo só deve ser visto por Responsáveis.",
                    stringsPubB,
                    true,
                    "maria",
                    "Receita da coca"
            );

            logger.info("Publicações de teste criadas com sucesso!");
        } catch (Exception e) {
            logger.severe("Erro ao criar publicações no ConfigBean: " + e.getMessage());
        }

        // --- TAGS, RATINGS, COMENTARIOS ---
        try{
            tagBean.create("Tag 1");
            tagBean.create("Tag 2");
            tagBean.create("Tag 3");
            tagBean.create("Tag 4");
        } catch (Exception e) { /* Ignorar */ }

        try{
            tagBean.associateTagPublicacao(2, 2);
        } catch (MyEntityNotFoundException e) { /* Ignorar */ }

        try{
            ratingBean.create(5, "maria", 2);
            ratingBean.create(3, "joao", 2);
            ratingBean.create(2, "admin", 2);
            ratingBean.create(4, "joao", 1);
            ratingBean.create(5, "maria", 1);
            ratingBean.create(1, "admin", 1);
        } catch (Exception e) { /* Ignorar */ }

        try{
            comentarioBean.create("Este é o primeiro comentário na publicacao 1", "maria", 1);
            comentarioBean.create("Este é o segundo comentário na publicacao 1", "joao", 1);
            comentarioBean.create("Este é o primeiro comentário na publicacao 2","joao", 2);
            comentarioBean.create("Este é o segundo comentário na publicacao 2","maria", 2);
        } catch (Exception e) { /* Ignorar */ }

        // --- EMAIL DE ARRANQUE ---
        try {
            emailBean.send(
                "admin@academics.pt", 
                "DAE Backend - Deploy Concluído",
                "O backend foi iniciado com sucesso.\nTimestamp: " + new Date().toString()
            );
        } catch (Exception e) {
            logger.severe("Falha ao enviar email de arranque: " + e.getMessage());
        }
        
        logger.info("DB initialization finished.");
    }

    // --- LÓGICA DE SEEDING DE FOTOS (NOVO) ---
    private void seedPhoto(String username, String resourceName) {
        try {
            User user = userBean.find(username);
            
            // Só fazemos upload se o user não tiver foto definida na BD
            // Isto evita estar sempre a reescrever ficheiros a cada restart do servidor
            if (user != null && (user.getPhoto() == null || user.getPhoto().isEmpty())) {
                
                // Ler a imagem da pasta 'resources/photos' dentro do .war
                InputStream is = this.getClass().getClassLoader().getResourceAsStream("photos/" + resourceName);
                
                if (is != null) {
                    // Reutiliza a lógica robusta do UserBean (que já lida com pastas Docker)
                    userBean.uploadPhoto(username, resourceName, is);
                    logger.info("Seeding: Foto de perfil atribuída a " + username);
                } else {
                    logger.warning("Seeding Falhou: Imagem não encontrada em resources/photos/" + resourceName);
                }
            }
        } catch (Exception e) {
            logger.warning("Seeding Falhou para " + username + ": " + e.getMessage());
        }
    }
}