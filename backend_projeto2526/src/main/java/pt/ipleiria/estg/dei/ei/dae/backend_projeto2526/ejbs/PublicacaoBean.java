package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.annotation.Resource;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.*;
import org.hibernate.Hibernate;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PublicacaoDetailDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.*;

import java.time.LocalDate;
import java.util.List;

@Stateless
public class PublicacaoBean {

    @PersistenceContext
    private EntityManager em;

    @Resource
    private SessionContext sessionContext;

    // --- INJEÇÃO DO BEAN DE HISTÓRICO ---
    @Inject
    private ActivityLogBean activityLogBean;

    // Criar uma nova publicação
    // EP13: Criar uma nova publicação com associação automática do autor
    public Publicacao create(String titulo, String dataStr, TipoPublicacao tipo, String resumo, List<String> palavrasChave, boolean confidencial, String usernameLogado, String areaCientifica) {

        // 1. Converter a String para LocalDate
        LocalDate data = LocalDate.parse(dataStr);

        // 2. Validação manual programática
        if (data != null && data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data da publicação não pode ser futura.");
        }

        // 3. Criar a instância
        Publicacao publicacao = new Publicacao(titulo, data, tipo, resumo, palavrasChave, confidencial, areaCientifica);

        // 4. REGRA CRÍTICA: Associar o criador como autor
        User autor = em.find(User.class, usernameLogado);
        if (autor == null) {
            throw new EntityNotFoundException("Utilizador não encontrado para associar como autor.");
        }
        publicacao.getAutores().add(autor);

        em.persist(publicacao);
        em.flush();

        // --- HISTÓRICO: REGISTAR UPLOAD ---
        // Passamos 'publicacao' como 4º argumento para ligar o log ao documento
        activityLogBean.create(autor, "UPLOAD", "Submeteu a publicação: " + titulo, publicacao);

        return publicacao;
    }

    // Procurar por ID
    public Publicacao find(long id) {
        Publicacao publicacao = em.find(Publicacao.class, id);

        if (publicacao != null) {
            // 👇 O TRUQUE DO LAZY LOADING 👇
            // Ao chamarmos .size(), obrigamos a base de dados a carregar os registos
            // enquanto a transação ainda está aberta.
            //publicacao.getDocumentos().size();

            // Alternativa se preferires ser explícito (requer import org.hibernate.Hibernate):
            Hibernate.initialize(publicacao.getDocumentos());
        }

        return publicacao;
    }

    // No PublicacaoBean.java

    public void delete(Long id, String usernameLogado, String roleLogado) throws SecurityException {
        Publicacao publicacao = em.find(Publicacao.class, id);

        if (publicacao == null) {
            throw new EntityNotFoundException("Publicação não encontrada.");
        }

        // 1. VERIFICAÇÃO DE SEGURANÇA
        boolean isAutor = publicacao.getAutores().stream()
                .anyMatch(a -> a.getUsername().equals(usernameLogado));

        boolean isGestor = "Administrador".equalsIgnoreCase(roleLogado) ||
                "Responsavel".equalsIgnoreCase(roleLogado);

        if (!isAutor && !isGestor) {
            throw new SecurityException("Não tem permissões para remover esta publicação.");
        }

        // 2. GUARDAR DADOS PARA O LOG FINAL (Antes de destruir o objeto)
        String tituloPublicacao = publicacao.getTitulo();
        User userQueApagou = em.find(User.class, usernameLogado);

        // 3. LIMPEZA DE FICHEIROS FÍSICOS (Evita lixo no disco)
        if (publicacao.getDocumentos() != null) {
            for (Documento doc : publicacao.getDocumentos()) {
                try {
                    if (doc.getFilepath() != null) {
                        java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get(doc.getFilepath()));
                    }
                } catch (Exception e) {
                    System.err.println("Aviso: Falha ao apagar ficheiro físico: " + doc.getFilepath());
                }
            }
        }

        // 4. LIMPEZA DE RELAÇÕES (CRÍTICO PARA EVITAR ERROS DE SQL)
        // A. Limpar Tags (ManyToMany)
        publicacao.getTags().clear();

        // B. Limpar Logs de Atividade ANTIGOS associados a esta publicação
        // Se não fizermos isto, a BD recusa apagar a publicação por causa da Foreign Key
        try {
            em.createQuery("DELETE FROM ActivityLog a WHERE a.publicacao.id = :pid")
                    .setParameter("pid", id)
                    .executeUpdate();
        } catch (Exception e) {
            System.out.println("Nota: Nenhum log antigo para limpar ou erro ignorável.");
        }

        // 5. APAGAR A PUBLICAÇÃO (Agora já é seguro)
        em.remove(publicacao);
        em.flush(); // Garante que a remoção ocorre já

        // 6. CRIAR O LOG DE "REMOÇÃO" (Sem apontar para a Publicação, pois ela já não existe)
        if (userQueApagou != null) {
            activityLogBean.create(
                    userQueApagou,
                    "REMOCAO",
                    "Apagou a publicação permanentemente: " + tituloPublicacao,
                    null // null porque a publicação deixou de existir
            );
        }
    }

    // EP14: Listar Publicações Ativas/Públicas com Paginação
    public List<Publicacao> getAll(int page, int size, String username, String role) {
        boolean hasFullAccess = "Administrador".equalsIgnoreCase(role) ||
                "Responsavel".equalsIgnoreCase(role);

        TypedQuery<Publicacao> query;

        if (hasFullAccess) {
            query = em.createQuery(
                    "SELECT DISTINCT p FROM Publicacao p LEFT JOIN FETCH p.autores ORDER BY p.dataPublicacao DESC",
                    Publicacao.class);
        } else {
            query = em.createQuery(
                    "SELECT DISTINCT p FROM Publicacao p LEFT JOIN FETCH p.autores " +
                            "WHERE p.confidencial = false OR EXISTS (SELECT a FROM p.autores a WHERE a.username = :username) " +
                            "ORDER BY p.dataPublicacao DESC",
                    Publicacao.class);
            query.setParameter("username", username);
        }

        return query.setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    public Publicacao findWithDetails(long id) {
        var publicacao = em.find(Publicacao.class, id);
        if (publicacao != null) {
            Hibernate.initialize(publicacao.getAutores());
            Hibernate.initialize(publicacao.getTags());
            Hibernate.initialize(publicacao.getComentarios());
            Hibernate.initialize(publicacao.getDocumentos());
        }
        return publicacao;
    }

    // EP16: Consultar "Minhas Publicações"
    public List<Publicacao> getPublicacoesByAutor(String username) {
        return em.createQuery(
                        "SELECT DISTINCT p FROM Publicacao p " +
                                "LEFT JOIN FETCH p.comentarios " +
                                "JOIN p.autores a WHERE a.username = :username",
                        Publicacao.class)
                .setParameter("username", username)
                .getResultList();
    }

    // EP18: Alterar Visibilidade
    public void updateVisibility(Long id, boolean confidencial) {
        Publicacao p = em.find(Publicacao.class, id);
        if (p != null) {
            p.setConfidencial(confidencial);
        }
    }

    // EP19: Consultar Publicações Confidenciais (Apenas para Responsáveis)
//    public List<Publicacao> getConfidenciais() {
//        return em.createQuery("SELECT p FROM Publicacao p WHERE p.confidencial = true", Publicacao.class)
//                .getResultList();
//    }

    public List<Publicacao> pesquisaAvancadaJPQL(
            Integer ano,
            String autor,
            String titulo,
            String username,
            String role) {

        boolean isGestor = "Administrador".equalsIgnoreCase(role)
                || "Responsavel".equalsIgnoreCase(role);

        StringBuilder jpql = new StringBuilder(
                "SELECT DISTINCT p FROM Publicacao p LEFT JOIN FETCH p.autores WHERE 1=1"
        );

        if (ano != null) {
            jpql.append(" AND p.dataPublicacao BETWEEN :inicioAno AND :fimAno");
        }

        if (autor != null && !autor.isBlank()) {
            jpql.append(" AND EXISTS (SELECT a FROM p.autores a WHERE LOWER(a.username) LIKE :autor)");
        }

        if (titulo != null && !titulo.isBlank()) {
            jpql.append(" AND LOWER(p.titulo) LIKE :titulo");
        }

        if (!isGestor) {
            jpql.append(" AND (p.confidencial = false " +
                    "OR EXISTS (SELECT a FROM p.autores a WHERE a.username = :username))");
        }

        jpql.append(" ORDER BY p.dataPublicacao DESC");

        TypedQuery<Publicacao> query =
                em.createQuery(jpql.toString(), Publicacao.class);

        if (ano != null) {
            LocalDate inicioAno = LocalDate.of(ano, 1, 1);
            LocalDate fimAno = LocalDate.of(ano, 12, 31);

            query.setParameter("inicioAno", inicioAno);
            query.setParameter("fimAno", fimAno);
        }

        if (autor != null && !autor.isBlank()) {
            query.setParameter("autor", "%" + autor.toLowerCase() + "%");
        }

        if (titulo != null && !titulo.isBlank()) {
            query.setParameter("titulo", "%" + titulo.toLowerCase() + "%");
        }

        if (!isGestor) {
            query.setParameter("username", username);
        }

        return query.getResultList();
    }


    // Método para ADICIONAR autor
    public void associarAutor(Long idPublicacao, String usernameAutor) {
        // 1. Buscar a Publicação
        Publicacao p = em.find(Publicacao.class, idPublicacao);
        if (p == null) {
            throw new EntityNotFoundException("Publicação não encontrada.");
        }

        // 2. Buscar o Utilizador
        User u = em.find(User.class, usernameAutor);
        if (u == null) {
            throw new EntityNotFoundException("Utilizador com username '" + usernameAutor + "' não encontrado.");
        }

        // 3. Verificar se já existe
        if (p.getAutores().contains(u)) {
            throw new IllegalArgumentException("O utilizador '" + usernameAutor + "' já é autor desta publicação.");
        }

        // 4. Adicionar (Usa o método que criámos na Entidade)
        p.addAutor(u);

        // (Opcional) Log de atividade
        // activityLogBean.create(u, "ASSOCIACAO", "Foi adicionado à publicação: " + p.getTitulo(), p);
    }

    // Método para REMOVER autor
    public void desassociarAutor(Long idPublicacao, String usernameAutor) {
        Publicacao p = em.find(Publicacao.class, idPublicacao);
        if (p == null) throw new EntityNotFoundException("Publicação não encontrada.");

        User u = em.find(User.class, usernameAutor);
        if (u == null) throw new EntityNotFoundException("Utilizador não encontrado.");

        if (!p.getAutores().contains(u)) {
            throw new IllegalArgumentException("Este utilizador não é autor desta publicação.");
        }

        // Regra de Negócio: Não deixar remover o último autor (opcional)
        if (p.getAutores().size() <= 1) {
            throw new IllegalStateException("A publicação tem de ter pelo menos um autor.");
        }

        p.removeAutor(u);
    }

    public void update(Long id, PublicacaoDetailDTO pDTO, String usernameLogado, String roleLogado)
            throws OptimisticLockException, SecurityException {

        Publicacao p = em.find(Publicacao.class, id);
        if (p == null) {
            throw new EntityNotFoundException("Publicação com ID " + id + " não encontrada.");
        }

        // --- SEGURANÇA ---
        boolean isAutor = p.getAutores().stream()
                .anyMatch(a -> a.getUsername().equals(usernameLogado));

        // No PublicacaoBean, protege a comparação:
        boolean isGestor = "Administrador".equalsIgnoreCase(roleLogado) ||
                "Responsavel".equalsIgnoreCase(roleLogado);

        if (!isAutor && !isGestor) {
            throw new SecurityException("Não tem permissão para editar esta publicação.");
        }

        // --- LOCK OTIMISTA ---
        if (pDTO.getVersion() < p.getVersion()) {
            throw new OptimisticLockException("Conflito de edição: a publicação foi alterada por outro utilizador.");
        }

        // --- ATUALIZAÇÃO ---
        p.setTitulo(pDTO.getTitulo());
        p.setResumo(pDTO.getResumo());
        p.setPalavrasChave(pDTO.getPalavrasChave());
        p.setConfidencial(pDTO.isConfidencial());
        p.setTipo(pDTO.getTipo());

        if (pDTO.getTags() != null) {
            p.getTags().clear();
            for (String tagName : pDTO.getTags()) {
                try {
                    Tag t = em.createQuery("SELECT t FROM Tag t WHERE t.nome = :nome", Tag.class)
                            .setParameter("nome", tagName)
                            .getSingleResult();
                    p.getTags().add(t);
                } catch (NoResultException e) {
                    // Ignora
                }
            }
        }

        em.merge(p);
        em.flush();

        // --- HISTÓRICO: REGISTAR EDIÇÃO ---
        User editor = em.find(User.class, usernameLogado);
        if (editor != null) {
            // Passamos 'p' como 4º argumento para ligar o log a esta publicação
            activityLogBean.create(editor, "EDICAO", "Editou a publicação: " + p.getTitulo(), p);
        }
    }
}