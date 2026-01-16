package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import java.util.logging.Logger;

@Startup
@Singleton
public class ConfigBean {

    private static final Logger logger = Logger.getLogger(ConfigBean.class.getName());

    @Inject
    private pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs.UserBean userBean;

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
                "Administrator" // Role exato conforme o switch do UserBean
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
        
        logger.info("DB initialization finished.");
    }
}