package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import org.hibernate.Hibernate;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.*;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.AccountSuspendedException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyConstraintViolationException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.security.Hasher;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.UserImportDTO;


import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.charset.StandardCharsets;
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

    // --- Create Genérico ---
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

    // --- Finders ---
    public User find(String username) {
        return em.find(User.class, username);
    }

    public User findOrFail(String username) throws MyEntityNotFoundException {
        User user = em.find(User.class, username);
        if (user == null) {
            throw new MyEntityNotFoundException("User with username '" + username + "' not found.");
        }
        return user;
    }

    public List<User> findAll() {
        return em.createQuery("SELECT u FROM User u ORDER BY u.name", User.class).getResultList();
    }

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

    // --- Atualizações ---

    public void updateUser(String username, String name, String email)
            throws MyEntityNotFoundException {

        User user = findOrFail(username);
        em.lock(user, LockModeType.OPTIMISTIC);

        user.setName(name);
        user.setEmail(email);
    }

    // -------------------------------------------------------------
    // --- [NOVO] ALTERAÇÃO DE ROLE (Native Query Hack) ---
    // -------------------------------------------------------------
    public void changeRole(String username, String newRole) throws MyEntityNotFoundException {
        // 1. Verificar se user existe
        User user = findOrFail(username);

        // 2. Verificar qual a role atual
        String currentRole = Hibernate.getClass(user).getSimpleName();
        
        if (currentRole.equals(newRole)) {
            return; // Nada a fazer
        }

        // 3. Validar se a nova role é válida
        if (getClassFromRole(newRole) == null) {
            throw new IllegalArgumentException("Role inválida: " + newRole);
        }

        // 4. QUERY NATIVA
        // Nota: 'users' é o nome da tabela (definido em @Table)
        // Nota: 'user_type' é o nome da coluna discriminadora (definido em @DiscriminatorColumn)
        int rowsUpdated = em.createNativeQuery("UPDATE users SET user_type = :newRole WHERE username = :username")
                .setParameter("newRole", newRole)
                .setParameter("username", username)
                .executeUpdate();

        if (rowsUpdated == 0) {
            throw new MyEntityNotFoundException("Erro ao atualizar a role: user não encontrado na BD.");
        }

        // 5. CRÍTICO: Limpar a cache do Hibernate
        // Como alterámos a BD "por trás" do Hibernate, temos de o forçar
        // a esquecer os dados antigos que tem em memória.
        em.flush(); // Garante que SQL pendente é executado
        em.clear(); // Limpa o Persistence Context
        
        logger.info("Role do utilizador " + username + " alterada de " + currentRole + " para " + newRole);
    }
    // -------------------------------------------------------------

    public void updatePassword(String username, String oldPassword, String newPassword)
            throws MyEntityNotFoundException {

        User user = findOrFail(username);

        if (!Hasher.verify(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("A password antiga está incorreta.");
        }

        em.lock(user, LockModeType.OPTIMISTIC);
        user.setPassword(Hasher.hash(newPassword));
    }

    public void toggleActive(String username) throws MyEntityNotFoundException {
        User user = findOrFail(username);
        em.lock(user, LockModeType.OPTIMISTIC);
        user.setActive(!user.isActive());
    }

    public User findWithSubscriptions(String username) throws MyEntityNotFoundException {
        try {
            return em.createQuery(
                            "SELECT u FROM User u LEFT JOIN FETCH u.subscribedTags WHERE u.username = :username",
                            User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            // Agora comporta-se EXATAMENTE como o findOrFail
            throw new MyEntityNotFoundException("Utilizador não encontrado com o username: " + username);
        }
    }

    // --- Recuperação de Password ---

    public void sendPasswordResetToken(String email) throws MyEntityNotFoundException {
        try {
            User user = em.createNamedQuery("findUserByEmail", User.class)
                    .setParameter("email", email)
                    .getSingleResult();

            em.lock(user, LockModeType.OPTIMISTIC);

            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenExpiry(new Date(System.currentTimeMillis() + 3600 * 1000));

            String link = "http://localhost:3000/auth/reset-password?token=" + token;

            emailBean.send(user.getEmail(), "Recuperacao de Password",
                    "Olá " + user.getName() + ",\n\n" +
                            "Recebemos um pedido para redefinir a sua password.\n" +
                            "Clique no link abaixo para criar uma nova password:\n\n" +
                            link + "\n\n" +
                            "Este link expira em 1 hora.\n" +
                            "Se não pediu isto, ignore este email.");

        } catch (NoResultException e) {
            throw new MyEntityNotFoundException("User not found with email: " + email);
        }
    }

    public void resetPassword(String token, String newPassword) throws MyEntityNotFoundException {
        logger.info("Tentativa de reset com token: " + token);

        try {
            User user = em.createNamedQuery("findUserByResetToken", User.class)
                    .setParameter("token", token)
                    .getSingleResult();

            if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().before(new Date())) {
                throw new IllegalArgumentException("O token de recuperação expirou ou é inválido.");
            }

            em.lock(user, LockModeType.OPTIMISTIC);
            user.setPassword(Hasher.hash(newPassword));
            user.setResetToken(null);
            user.setResetTokenExpiry(null);

        } catch (NoResultException e) {
            throw new MyEntityNotFoundException("Token inválido ou utilizador não encontrado.");
        }
    }

    // --- FUNCIONALIDADE DE FOTOS DE PERFIL (NOVO) ---

    private String getPhotoFolderPath() {
        // 1. Tenta ler Variável de Ambiente do Docker (CORREÇÃO: usar getenv para variáveis de ambiente)
        String env = System.getenv("PHOTOS_DIR");
        if (env != null && !env.trim().isEmpty()) {
            return env;
        }

        // 2. Tenta ler Propriedade de Sistema (Fallback para -DPHOTOS_DIR)
        String prop = System.getProperty("PHOTOS_DIR");
        if (prop != null && !prop.trim().isEmpty()) {
            return prop;
        }

        // 3. Fallback final: Pasta 'photos' dentro da pasta de dados do servidor
        String dataDir = System.getProperty("jboss.server.data.dir");
        return dataDir + File.separator + "photos";
    }

    public void uploadPhoto(String username, String filename, InputStream content) 
            throws MyEntityNotFoundException, IOException {
        
        User user = findOrFail(username);
        
        String folderPath = getPhotoFolderPath();
        File folder = new File(folderPath);
        if (!folder.exists()) {
            folder.mkdirs(); // Cria a diretoria se não existir
        }

        // --- CORREÇÃO: SANITIZAR O NOME DO FICHEIRO ---
        // 1. Garante que só temos o nome do ficheiro (remove paths absolutos de browsers antigos)
        filename = Paths.get(filename).getFileName().toString();
        // 2. Substitui caracteres problemáticos por underscore
        String safeFilename = filename.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
        // ----------------------------------------------

        // 3. Apagar foto antiga se existir
        if (user.getPhoto() != null && !user.getPhoto().isEmpty()) {
            File oldFile = new File(folderPath + File.separator + user.getPhoto());
            if (oldFile.exists()) {
                oldFile.delete();
            }
        }

        // 4. Criar nome único usando o safeFilename
        String uniqueFilename = username + "_" + System.currentTimeMillis() + "_" + safeFilename;
        String filePath = folderPath + File.separator + uniqueFilename;

        // 5. Gravar ficheiro no disco
        Files.copy(content, Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);

        // 6. Atualizar BD
        em.lock(user, LockModeType.OPTIMISTIC);
        user.setPhoto(uniqueFilename);
        
        logger.info("Foto atualizada para o user " + username + ": " + uniqueFilename);
    }

    public File getPhoto(String username) throws MyEntityNotFoundException {
        User user = findOrFail(username);
        
        if (user.getPhoto() == null || user.getPhoto().isEmpty()) {
            return null; // User não tem foto
        }

        String folderPath = getPhotoFolderPath();
        File file = new File(folderPath + File.separator + user.getPhoto());
        
        return file.exists() ? file : null;
    }

    // --- IMPORTAÇÃO CSV (NOVO) ---
    
    public UserImportDTO importUsers(InputStream inputStream) {
        UserImportDTO result = new UserImportDTO();
        result.setSuccessCount(0);
        result.setTotalProcessed(0);
        
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            
            // Ler a primeira linha (cabeçalho) para a descartar
            // username;password;name;email;role
            br.readLine(); 

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue; // Ignorar linhas em branco
                }
                
                result.setTotalProcessed(result.getTotalProcessed() + 1);
                
                String[] parts = line.split(";");
                
                // Validação básica de colunas
                if (parts.length < 5) {
                    result.addErrorMessage("Linha " + (result.getTotalProcessed() + 1) + ": Formato inválido (colunas em falta).");
                    continue;
                }

                String username = parts[0].trim();
                String password = parts[1].trim();
                String name = parts[2].trim();
                String email = parts[3].trim();
                String role = parts[4].trim();

                try {
                    // Reutilizamos a lógica de negócio robusta do create
                    // Nota: O create já verifica se o user existe antes de fazer persist, 
                    // por isso é seguro chamar dentro do loop sem partir a transação.
                    this.create(username, password, name, email, role);
                    
                    result.setSuccessCount(result.getSuccessCount() + 1);
                    
                } catch (MyEntityExistsException e) {
                    result.addErrorMessage("Linha " + (result.getTotalProcessed() + 1) + ": Utilizador já existe (" + username + ").");
                } catch (IllegalArgumentException e) {
                    result.addErrorMessage("Linha " + (result.getTotalProcessed() + 1) + ": Dados inválidos para " + username + " (" + e.getMessage() + ").");
                } catch (Exception e) {
                    result.addErrorMessage("Linha " + (result.getTotalProcessed() + 1) + ": Erro inesperado ao criar " + username + ".");
                    logger.severe("Erro na importação CSV para " + username + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            logger.severe("Erro IO ao ler ficheiro CSV: " + e.getMessage());
            result.addErrorMessage("Erro fatal ao ler o ficheiro.");
        }
        
        return result;
    }

    // -------------------------------------------------------------
    // --- PAGINAÇÃO (Server-Side Pagination) ---
    // -------------------------------------------------------------

    public long count() {
        // Retorna o número total de registos na tabela users
        return em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
    }

    public List<User> findAll(int page, int limit) {
        // Validações de segurança
        if (page < 1) page = 1;
        if (limit < 1) limit = 10;

        // Cálculo do Ponto de Partida (Offset)
        // Exemplo: Página 2 com limite 10. Offset = (2-1)*10 = 10.
        // Ignora os primeiros 10 e traz os próximos.
        int offset = (page - 1) * limit;

        return em.createQuery("SELECT u FROM User u ORDER BY u.name", User.class)
                .setFirstResult(offset) // Salta X registos
                .setMaxResults(limit)   // Traz apenas Y registos
                .getResultList();
    }

    // ------------------------------------------------

    // --- Auxiliares e Auth ---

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

    // Alteramos a assinatura para permitir lançar a exceção de negócio
    public User authenticate(final String username, final String password) throws AccountSuspendedException {
        
        var user = find(username);

        // 1. Primeiro verificamos APENAS as credenciais (Username + Password)
        if (user != null && Hasher.verify(password, user.getPassword())) {
            
            // 2. Se as credenciais estão certas, verificamos o ESTADO
            if (!user.isActive()) {
                logger.warning("Tentativa de login bloqueada (Conta Suspensa): " + username);
                
                // AQUI está o segredo: Lançamos o erro específico que o Mapper vai apanhar
                throw new AccountSuspendedException("A sua conta encontra-se suspensa. Contacte os serviços académicos.");
            }

            // 3. Tudo OK
            return user;
        }

        // Se falhar no passo 1 (user não existe OU password errada)
        return null;
    }

    public void remove(String username) throws MyEntityNotFoundException, MyConstraintViolationException {
        User user = findOrFail(username);
        
        try {
            // No projeto final, poderias verificar manualmente se user.getPublicacoes().isEmpty()
            // mas o flush() com try-catch é a forma mais robusta de lidar com a integridade da BD.
            
            em.remove(user);
            em.flush(); // FORÇA a execução do DELETE para apanhar violações de FK imediatamente
            
            logger.info("Utilizador eliminado com sucesso: " + username);

        } catch (PersistenceException e) {
            // Captura erro de integridade referencial (FK constraint)
            logger.warning("Falha ao eliminar " + username + ": Integridade referencial violada.");
            
            throw new MyConstraintViolationException(
                "Não é possível eliminar o utilizador '" + username + 
                "' porque existem registos associados (histórico de publicações ou atividades). " +
                "Recomenda-se que 'Suspenda' a conta em vez de a eliminar."
            );
        }
    }

    public boolean isUserActive(String username) {
        try {
            return em.createQuery("SELECT u.active FROM User u WHERE u.username = :username", Boolean.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return false;
        }
    }

    public void subscribeTag(String username, int tagId) throws MyEntityNotFoundException {
        User user = findOrFail(username);
        Tag tag = em.find(Tag.class, tagId);

        if (tag == null) {
            throw new MyEntityNotFoundException("Tag não encontrada com id: " + tagId);
        }

        // 1. Atualização Bidirecional (Garante consistência em memória)
        if (!user.getSubscribedTags().contains(tag)) {
            user.getSubscribedTags().add(tag);
            tag.getUsers().add(user); // <--- CRUCIAL: Atualizar o lado inverso!
        }

        // 2. Forçar Persistência
        // O merge garante que o JPA deteta as mudanças nas listas
        em.merge(user);
        em.merge(tag);
        em.flush(); // Envia o SQL (INSERT INTO users_tags...) imediatamente para a BD
    }

    public void unsubscribeTag(String username, int tagId) throws MyEntityNotFoundException {
        User user = findOrFail(username);
        Tag tag = em.find(Tag.class, tagId);

        if (tag != null) {
            // 1. Remoção Bidirecional
            if (user.getSubscribedTags().contains(tag)) {
                user.getSubscribedTags().remove(tag);
                tag.getUsers().remove(user); // <--- CRUCIAL
            }

            // 2. Forçar Persistência
            em.merge(user);
            em.merge(tag);
            em.flush(); // Envia o SQL (DELETE FROM users_tags...) imediatamente
        }
    }
}