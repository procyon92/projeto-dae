package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Administrador;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Colaborador;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Responsavel;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Hasher;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

@Stateless
public class UserBean {

    @PersistenceContext
    private EntityManager em;

    @Inject
    private EmailBean emailBean;

    private static final Logger logger = Logger.getLogger("UserBean");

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
    }

    // 6. UpdatePassword: Apenas segurança (Troca manual quando logado)
    public void updatePassword(String username, String oldPassword, String newPassword)
            throws MyEntityNotFoundException {

        User user = findOrFail(username);

        if (!Hasher.verify(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("A password antiga está incorreta.");
        }

        em.lock(user, LockModeType.OPTIMISTIC);
        user.setPassword(Hasher.hash(newPassword));
    }

    // 7. Toggle Active (Soft Delete)
    public void toggleActive(String username) throws MyEntityNotFoundException {
        User user = findOrFail(username);
        em.lock(user, LockModeType.OPTIMISTIC);
        user.setActive(!user.isActive());
    }

    // --- NOVO: LÓGICA DE RECUPERAÇÃO DE PASSWORD (FORGOT PASSWORD) ---

    public void sendPasswordResetToken(String email) throws MyEntityNotFoundException {
        try {
            // Usa a NamedQuery definida na entidade User
            User user = em.createNamedQuery("findUserByEmail", User.class)
                    .setParameter("email", email)
                    .getSingleResult();

            // Lock Otimista para garantir consistência
            em.lock(user, LockModeType.OPTIMISTIC);

            // 1. Gerar Token (UUID) e Data de Expiração (1 hora)
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            // 3600 segundos * 1000 milissegundos
            user.setResetTokenExpiry(new Date(System.currentTimeMillis() + 3600 * 1000));

            // 2. Enviar Email
            // Assume-se que o Frontend corre na porta 3000
            String link = "http://localhost:3000/auth/reset-password?token=" + token;

            emailBean.send(user.getEmail(), "Recuperacao de Password",
                    "Olá " + user.getName() + ",\n\n" +
                            "Recebemos um pedido para redefinir a sua password.\n" +
                            "Clique no link abaixo para criar uma nova password:\n\n" +
                            link + "\n\n" +
                            "Este link expira em 1 hora.\n" +
                            "Se não pediu isto, ignore este email.");

        } catch (NoResultException e) {
            // Se o email não existir, lançamos a exceção para o AuthService tratar
            throw new MyEntityNotFoundException("User not found with email: " + email);
        }
    }

    public void resetPassword(String token, String newPassword) throws MyEntityNotFoundException {
        // LOG DE DEBUG PARA VER O QUE CHEGA
        logger.info("Tentativa de reset com token: " + token);

        try {
            User user = em.createNamedQuery("findUserByResetToken", User.class)
                    .setParameter("token", token)
                    .getSingleResult();

            logger.info("Utilizador encontrado: " + user.getUsername());

            // 1. Validar Expiração
            if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().before(new Date())) {
                logger.warning("Token expirado para user: " + user.getUsername());
                throw new IllegalArgumentException("O token de recuperação expirou ou é inválido.");
            }

            // 2. Atualizar Password
            em.lock(user, LockModeType.OPTIMISTIC);
            user.setPassword(Hasher.hash(newPassword));

            // 3. Consumir o token
            user.setResetToken(null);
            user.setResetTokenExpiry(null);

            logger.info("Password alterada com sucesso para: " + user.getUsername());

        } catch (NoResultException e) {
            logger.severe("ERRO CRÍTICO: Token não encontrado na BD: " + token);
            throw new MyEntityNotFoundException("Token inválido ou utilizador não encontrado.");
        }
    }

    // -----------------------------------------------------------------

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
                user.isActive()) {
            return user;
        }
        return null;
    }

    public void remove(String username) throws MyEntityNotFoundException {
        User user = findOrFail(username);
        em.remove(user);
    }

    // Permite verificar se o user está ativo sem carregar a entidade toda
    public boolean isUserActive(String username) {
        try {
            return em.createQuery("SELECT u.active FROM User u WHERE u.username = :username", Boolean.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return false; // Se não existe, não está ativo
        }
    }
}