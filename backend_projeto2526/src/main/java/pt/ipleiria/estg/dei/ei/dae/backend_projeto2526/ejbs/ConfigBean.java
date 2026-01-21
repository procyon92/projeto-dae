package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.TipoPublicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.Date;

@Startup
@Singleton
public class ConfigBean {

    private static final Logger logger = Logger.getLogger(ConfigBean.class.getName());

    @Inject
    private pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean userBean;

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
            userBean.create(
                "admin", 
                "123", 
                "Administrador Principal", 
                "admin@academics.pt",
                "Administrador" // Role exato conforme o switch do UserBean
            );
        } catch (MyEntityExistsException e) {
            // Ignorar se já existir (comum ao reiniciar o servidor)
            logger.warning("Admin user already exists: " + e.getMessage());
        } catch (Exception e) {
            logger.severe("Error creating admin: " + e.getMessage());
        }

        // 2. Criar Colaborador
        try {
            userBean.create(
                "joao", 
                "123", 
                "João Colaborador", 
                "joao@academics.pt",
                "Colaborador"
            );
        } catch (MyEntityExistsException e) {
            logger.warning("Colaborador user already exists: " + e.getMessage());
        } catch (Exception e) {
            logger.severe("Error creating colaborador: " + e.getMessage());
        }

        // 3. Criar Responsável
        try {
            userBean.create(
                "maria", 
                "123", 
                "Maria Responsável", 
                "maria@academics.pt",
                "Responsavel"
            );
        } catch (MyEntityExistsException e) {
            logger.warning("Responsavel user already exists: " + e.getMessage());
        } catch (Exception e) {
            logger.severe("Error creating responsavel: " + e.getMessage());
        }

        try {
            userBean.create(
                    "maria2",
                    "123",
                    "Maria2 Responsável",
                    "maria2@academics.pt",
                    "Responsavel"
            );
        } catch (MyEntityExistsException e) {
            logger.warning("Responsavel user already exists: " + e.getMessage());
        } catch (Exception e) {
            logger.severe("Error creating responsavel: " + e.getMessage());
        }

        try {
            List<String> stringsPubA = new ArrayList<>();
            stringsPubA.add("Java");
            stringsPubA.add("Jakarta");
            stringsPubA.add("Docker");
            // ATENÇÃO À ORDEM: titulo, data(String), tipo, resumo, palavras, confidencial, area, autor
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
            stringsPubA.add("Java");
            stringsPubA.add("Jakarta");
            // ATENÇÃO À ORDEM: titulo, data(String), tipo, resumo, palavras, confidencial, area, autor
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

        try{
            tagBean.create("Tag 1");
            tagBean.create("Tag 2");
            tagBean.create("Tag 3");
            tagBean.create("Tag 4");

            logger.info("Tags de teste criadas com sucesso!");
        } catch (MyEntityExistsException e) {
            logger.severe("Falha ao criar tags no arranque: " + e.getMessage());
        }

        try{
            ratingBean.create(5, "maria", 2);
            ratingBean.create(3, "joao", 2);
            ratingBean.create(2, "admin", 2);
            ratingBean.create(4, "joao", 1);
            ratingBean.create(5, "maria", 1);
            ratingBean.create(1, "admin", 1);

            logger.info("Ratings de teste criadas com sucesso!");
        } catch (MyEntityNotFoundException e) {
            logger.severe("Falha ao criar ratings no arranque: " + e.getMessage());
        }

        try{
            comentarioBean.create("Este é o primeiro comentário na publicacao 1", "maria", 1);
            comentarioBean.create("Este é o segundo comentário na publicacao 1", "joao", 1);
            comentarioBean.create("Este é o primeiro comentário na publicacao 2","joao", 2);
            comentarioBean.create("Este é o segundo comentário na publicacao 2","maria", 2);

            logger.info("Comentarios de teste criados com sucesso!");
        } catch (MyEntityNotFoundException e) {
            logger.severe("Falha ao criar comentarios no arranque: " + e.getMessage());
        }

        try {
            emailBean.send(
                "admin@academics.pt", // Envia para o admin ou para um email de logs
                "DAE Backend - Deploy Concluído",
                "O backend foi iniciado com sucesso e a base de dados foi populada.\n" +
                "Timestamp: " + new Date().toString()
            );
            logger.info("Email de notificação de arranque enviado para o Mailtrap.");
        } catch (Exception e) {
            // Nunca deixar que uma falha no email impeça o servidor de arrancar
            logger.severe("Falha ao enviar email de arranque: " + e.getMessage());
        }
        
        logger.info("DB initialization finished.");
    }
}