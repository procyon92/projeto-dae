package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import java.util.logging.Logger;

@Startup
@Singleton
public class ConfigBean {

    // Melhoria: Usar a classe para definir o nome do Logger (ajuda no debug)
    private static final Logger logger = Logger.getLogger(ConfigBean.class.getName());

    @Inject
    private pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean userBean;

    @PostConstruct
    public void populateDB() {
        logger.info("Initializing DB with sample data...");

        try {
            // 1. Criar um Administrador
            // CORREÇÃO CRÍTICA: O método agora chama-se createAdministrador
            userBean.createAdministrador(
                "admin", 
                "123", // A password será convertida em hash dentro do UserBean
                "Administrador Principal", 
                "admin@academics.pt"
            );

            // 2. Criar um Colaborador
            userBean.createColaborador(
                "joao", 
                "123", 
                "João Colaborador", 
                "joao@academics.pt"
            );

            // 3. Criar um Responsável
            userBean.createResponsavel(
                "maria", 
                "123", 
                "Maria Responsável", 
                "maria@academics.pt"
            );
            
            logger.info("DB initialized successfully!");

        } catch (Exception e) {
            // Log de erro robusto para apanhar falhas no arranque
            logger.severe("Error populating DB: " + e.getMessage());
        }
    }
}