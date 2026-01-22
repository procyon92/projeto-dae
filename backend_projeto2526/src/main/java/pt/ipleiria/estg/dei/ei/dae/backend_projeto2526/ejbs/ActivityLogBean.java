package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.ActivityLog;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;

import java.util.List;

@Stateless
public class ActivityLogBean {

    @PersistenceContext
    private EntityManager em;

    /**
     * Cria um novo registo de histórico associado a uma publicação.
     * Usado para: Uploads, Edições, etc.
     */
    public void create(User user, String type, String description, Publicacao publicacao) {
        ActivityLog log = new ActivityLog(type, description, user, publicacao);
        em.persist(log);
    }

    /**
     * Sobrecarga do método create para logs genéricos sem publicação associada.
     * Usado para: Login, Logout, Alteração de Perfil, etc.
     */
    public void create(User user, String type, String description) {
        // Chama o construtor que aceita null na publicação
        ActivityLog log = new ActivityLog(type, description, user, null);
        em.persist(log);
    }

    /**
     * Retorna o histórico completo (apenas para Administradores).
     */
    public List<ActivityLog> getAllLogs() {
        return em.createNamedQuery("getAllActivityLogs", ActivityLog.class)
                .getResultList();
    }

    /**
     * Retorna o histórico de um utilizador específico.
     */
    public List<ActivityLog> getUserLogs(String username) {
        return em.createNamedQuery("getUserActivityLogs", ActivityLog.class)
                .setParameter("username", username)
                .getResultList();
    }

    /**
     * Retorna o histórico de uma publicação específica.
     * Novo método necessário para o endpoint /api/publicacoes/{id}/historico
     */
    public List<ActivityLog> getPublicacaoLogs(long publicacaoId) {
        return em.createNamedQuery("getPublicacaoLogs", ActivityLog.class)
                .setParameter("publicacaoId", publicacaoId)
                .getResultList();
    }
}