package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Administrador;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Colaborador;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Responsavel;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Hasher;

import java.util.ArrayList;
import java.util.List;

@Stateless
public class UserBean {

    @PersistenceContext
    private EntityManager em;

    // 1. Create Genérico (Mantido igual)
    public void create(String username, String password, String name, String email, String role)
            throws MyEntityExistsException {

        if (exists(username)) {
            throw new MyEntityExistsException("User with username '" + username + "' already exists.");
        }

        String hashedPassword = Hasher.hash(password);
        User user = null;

        switch (role) {
            case "Administrador":
                user = new Administrador(username, hashedPassword, name, email);
                break;
            case "Colaborador":
                user = new Colaborador(username, hashedPassword, name, email);
                break;
            case "Responsavel":
                user = new Responsavel(username, hashedPassword, name, email);
                break;
            default:
                throw new IllegalArgumentException("Invalid role provided: " + role);
        }

        em.persist(user);
    }

    // 2. Find (Simples)
    public User find(String username) {
        return em.find(User.class, username);
    }

    // 3. FindOrFail
    public User findOrFail(String username) throws MyEntityNotFoundException {
        User user = em.find(User.class, username);
        if (user == null) {
            throw new MyEntityNotFoundException("User with username '" + username + "' not found.");
        }
        return user;
    }

    // 4. FindAll
    public List<User> findAll() {
        return em.createQuery("SELECT u FROM User u ORDER BY u.name", User.class).getResultList();
    }

    // 4.1 FindAll com Filtro
    public List<User> findAll(String role) {
        if (role == null || role.isEmpty()) {
            return findAll();
        }
        Class<? extends User> userClass = getClassFromRole(role);
        if (userClass == null) {
            return new ArrayList<>();
        }
        return em.createQuery(
                "SELECT u FROM User u WHERE TYPE(u) = :type ORDER BY u.name", User.class)
                .setParameter("type", userClass)
                .getResultList();
    }

    // --- MÉTODOS DE ATUALIZAÇÃO REFATORIZADOS ---

    // 5. UpdateUser: Apenas dados de perfil (sem password)
    public void updateUser(String username, String name, String email)
            throws MyEntityNotFoundException {

        User user = findOrFail(username);
        em.lock(user, LockModeType.OPTIMISTIC);

        user.setName(name);
        user.setEmail(email);
        // Nota: Não mexemos na password aqui. Segurança primeiro.
    }

    // 6. UpdatePassword: Apenas segurança
    public void updatePassword(String username, String oldPassword, String newPassword)
            throws MyEntityNotFoundException {

        User user = findOrFail(username);

        // 6.1. Validar se a password antiga corresponde ao hash na BD
        if (!Hasher.verify(oldPassword, user.getPassword())) {
            // Utilizamos IllegalArgumentException. Deves ter um ExceptionMapper para mapear
            // isto para HTTP 400 ou 403.
            throw new IllegalArgumentException("A password antiga está incorreta.");
        }

        // 6.2. Lock Otimista antes da alteração crítica
        em.lock(user, LockModeType.OPTIMISTIC);

        // 6.3. Atualizar com o novo hash
        user.setPassword(Hasher.hash(newPassword));
    }

    // 7. Toggle Active (Soft Delete)
    public void toggleActive(String username) throws MyEntityNotFoundException {
        User user = findOrFail(username);
        em.lock(user, LockModeType.OPTIMISTIC);
        user.setActive(!user.isActive());
    }

    // --- AUXILIARES ---

    private boolean exists(String username) {
        Long count = em.createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count > 0;
    }

    private Class<? extends User> getClassFromRole(String role) {
        switch (role) {
            case "Administrador":
                return Administrador.class;
            case "Colaborador":
                return Colaborador.class;
            case "Responsavel":
                return Responsavel.class;
            default:
                return null;
        }
    }

    // 8. Autenticação (Usado no Login)
    public User authenticate(String username, String password) {
        User user = find(username);
        if (user != null &&
                Hasher.verify(password, user.getPassword()) &&
                user.isActive()) { // Garantir que user suspenso não faz login
            return user;
        }
        return null;
    }

    // Adicionar em UserBean.java

    public void remove(String username) throws MyEntityNotFoundException {
        User user = findOrFail(username);
        // Se houver relações (ex: documentos), o Hibernate vai reclamar.
        // O ideal é usar Soft Delete (toggleActive), mas se o enunciado pede remover:
        em.remove(user); 
    }
}