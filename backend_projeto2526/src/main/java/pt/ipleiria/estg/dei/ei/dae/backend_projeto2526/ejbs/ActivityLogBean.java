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

    // --- CRIAÇÃO (MANTÉM-SE IGUAL) ---

    public void create(User user, String type, String description, Publicacao publicacao) {
        ActivityLog log = new ActivityLog(type, description, user, publicacao);
        em.persist(log);
    }

    public void create(User user, String type, String description) {
        ActivityLog log = new ActivityLog(type, description, user, null);
        em.persist(log);
    }

    // --- CENÁRIO 1: TODOS OS LOGS (ADMIN) ---

    public long countAll() {
        return em.createQuery("SELECT COUNT(l) FROM ActivityLog l", Long.class)
                .getSingleResult();
    }

    public List<ActivityLog> getAllLogs(int page, int limit) {
        if (page < 1) page = 1;
        if (limit < 1) limit = 10;

        return em.createNamedQuery("getAllActivityLogs", ActivityLog.class)
                .setFirstResult((page - 1) * limit)
                .setMaxResults(limit)
                .getResultList();
    }

    // --- CENÁRIO 2: LOGS DE UM UTILIZADOR ---

    public long countUserLogs(String username) {
        return em.createQuery("SELECT COUNT(l) FROM ActivityLog l WHERE l.user.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
    }

    public List<ActivityLog> getUserLogs(String username, int page, int limit) {
        if (page < 1) page = 1;
        if (limit < 1) limit = 10;

        return em.createNamedQuery("getUserActivityLogs", ActivityLog.class)
                .setParameter("username", username)
                .setFirstResult((page - 1) * limit)
                .setMaxResults(limit)
                .getResultList();
    }

    // --- CENÁRIO 3: LOGS DE UMA PUBLICAÇÃO ---

    public long countPublicacaoLogs(long publicacaoId) {
        return em.createQuery("SELECT COUNT(l) FROM ActivityLog l WHERE l.publicacao.id = :publicacaoId", Long.class)
                .setParameter("publicacaoId", publicacaoId)
                .getSingleResult();
    }

    public List<ActivityLog> getPublicacaoLogs(long publicacaoId, int page, int limit) {
        if (page < 1) page = 1;
        if (limit < 1) limit = 10;

        return em.createNamedQuery("getPublicacaoLogs", ActivityLog.class)
                .setParameter("publicacaoId", publicacaoId)
                .setFirstResult((page - 1) * limit)
                .setMaxResults(limit)
                .getResultList();
    }
}