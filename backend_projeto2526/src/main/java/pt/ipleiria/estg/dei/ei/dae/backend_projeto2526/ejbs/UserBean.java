package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Administrador;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Colaborador;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Responsavel;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Hasher;

@Stateless
public class UserBean {

    @PersistenceContext
    private EntityManager em;

    // REMOVIDO: @Inject private Hasher hasher;
    // O Hasher é uma classe utilitária com métodos estáticos, não se injeta.

    // 1. Criar Administrador
    public void createAdministrador(String username, String password, String name, String email) {
        if (exists(username)) {
            // TODO: Ficha 5 - Lançar MyEntityExistsException
            System.err.println("WARNING: User " + username + " already exists.");
            return;
        }

        // Hasher.hash é chamado estaticamente
        var administrador = new Administrador(username, Hasher.hash(password), name, email);
        em.persist(administrador);
    }

    // 2. Criar Colaborador
    public void createColaborador(String username, String password, String name, String email) {
        if (exists(username)) {
            System.err.println("WARNING: User " + username + " already exists.");
            return;
        }

        var colaborador = new Colaborador(username, Hasher.hash(password), name, email);
        em.persist(colaborador);
    }

    // 3. Criar Responsável
    public void createResponsavel(String username, String password, String name, String email) {
        if (exists(username)) {
            System.err.println("WARNING: User " + username + " already exists.");
            return;
        }

        var responsavel = new Responsavel(username, Hasher.hash(password), name, email);
        em.persist(responsavel);
    }

    // 4. Find Genérico
    public User find(String username) {
        return em.find(User.class, username);
    }

    // 5. Find com verificação (Para Ficha 5)
    public User findOrFail(String username) {
        var user = em.find(User.class, username);
        if (user == null) {
            // TODO: Ficha 5 - Lançar MyEntityNotFoundException
            System.err.println("ERROR: User " + username + " not found.");
            return null;
        }
        return user;
    }

    // Auxiliar para evitar repetição de código
    private boolean exists(String username) {
        // Otimização: count é mais leve que trazer a entidade inteira se só queremos
        // saber se existe
        Long count = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count > 0;
    }

    public User authenticate(String username, String password) {
        User user = find(username);
        // Se o utilizador existe e a password (em texto limpo) coincide com o hash na BD
        if (user != null && Hasher.verify(password, user.getPassword())) {
            return user;
        }
        return null;
    }
}