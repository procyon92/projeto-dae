package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.*;
import org.hibernate.Hibernate;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PublicacaoDetailDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
public class PublicacaoBean {

    @PersistenceContext
    private EntityManager em;

    @Resource
    private SessionContext sessionContext;

    @Inject
    private ActivityLogBean activityLogBean;

    @EJB
    private EmailBean emailBean;

    public Publicacao create(String titulo, String dataStr, TipoPublicacao tipo, String resumo, List<String> palavrasChave, boolean confidencial, String usernameLogado, String areaCientifica) {
        LocalDate data = LocalDate.parse(dataStr);

        if (data != null && data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data da publicação não pode ser futura.");
        }

        Publicacao publicacao = new Publicacao(titulo, data, tipo, resumo, palavrasChave, confidencial, areaCientifica);

        User autor = em.find(User.class, usernameLogado);
        if (autor == null) {
            throw new EntityNotFoundException("Utilizador não encontrado para associar como autor.");
        }
        publicacao.getAutores().add(autor);

        em.persist(publicacao);
        em.flush();
        sendNotifications(publicacao, "Nova Publicação Criada");

        activityLogBean.create(autor, "UPLOAD", "Submeteu a publicação: " + titulo, publicacao);

        return publicacao;
    }

    public Publicacao find(long id) {
        Publicacao publicacao = em.find(Publicacao.class, id);
        if (publicacao != null) {
            Hibernate.initialize(publicacao.getDocumentos());
        }
        return publicacao;
    }

    // --- CORREÇÃO DO DELETE (ERRO 1) ---
    public void delete(Long id, String usernameLogado, String roleLogado) throws SecurityException {
        Publicacao publicacao = em.find(Publicacao.class, id);

        if (publicacao == null) {
            throw new EntityNotFoundException("Publicação não encontrada.");
        }

        boolean isAutor = publicacao.getAutores().stream()
                .anyMatch(a -> a.getUsername().equals(usernameLogado));

        boolean isGestor = "Administrador".equalsIgnoreCase(roleLogado) ||
                "Responsavel".equalsIgnoreCase(roleLogado);

        if (!isAutor && !isGestor) {
            throw new SecurityException("Não tem permissões para remover esta publicação.");
        }

        String tituloPublicacao = publicacao.getTitulo();
        User userQueApagou = em.find(User.class, usernameLogado);

        // 1. Apagar ficheiros físicos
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

        // 2. Limpar Tags
        publicacao.getTags().clear();

        // 3. LIMPEZA ROBUSTA DOS LOGS (Resolve o ConstraintViolationException)
        // Executamos e fazemos flush imediatamente para garantir que a BD sabe que os
        // logs foram apagados
        em.createQuery("DELETE FROM ActivityLog a WHERE a.publicacao.id = :pid")
                .setParameter("pid", id)
                .executeUpdate();

        em.flush(); // <--- CRUCIAL: Garante que os logs desaparecem antes de apagar a publicação

        // 4. Apagar Publicação
        em.remove(publicacao);
        em.flush();
        sendNotifications(publicacao, "Publicacao Removida");

        // 5. Log Final (sem FK)
        if (userQueApagou != null) {
            activityLogBean.create(
                    userQueApagou,
                    "REMOCAO",
                    "Apagou a publicação permanentemente: " + tituloPublicacao,
                    null);
        }
    }

    // --- CORREÇÃO DO LAZY LOADING (ERRO 2) ---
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
                            "WHERE p.confidencial = false OR EXISTS (SELECT a FROM p.autores a WHERE a.username = :username) "
                            +
                            "ORDER BY p.dataPublicacao DESC",
                    Publicacao.class);
            query.setParameter("username", username);
        }

        List<Publicacao> resultados = query.setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();

        // [CORREÇÃO] Inicializar Ratings para evitar LazyInitializationException no
        // toDTO()
        for (Publicacao p : resultados) {
            Hibernate.initialize(p.getRatings());
        }

        return resultados;
    }

    public Publicacao findWithDetails(long id) {
        var publicacao = em.find(Publicacao.class, id);
        if (publicacao != null) {
            Hibernate.initialize(publicacao.getAutores());
            Hibernate.initialize(publicacao.getTags());
            Hibernate.initialize(publicacao.getComentarios());
            Hibernate.initialize(publicacao.getDocumentos());
            Hibernate.initialize(publicacao.getRatings()); // Garante que a média funciona nos detalhes
            Hibernate.initialize(publicacao.getPalavrasChave());
        }
        return publicacao;
    }

    public List<Publicacao> getPublicacoesByAutor(String username) {
        var lista = em.createQuery(
                "SELECT DISTINCT p FROM Publicacao p " +
                        "LEFT JOIN FETCH p.comentarios " +
                        "JOIN p.autores a WHERE a.username = :username",
                Publicacao.class)
                .setParameter("username", username)
                .getResultList();

        // Inicializar ratings também aqui
        lista.forEach(p -> Hibernate.initialize(p.getRatings()));
        return lista;
    }

    public void updateVisibility(Long id, boolean confidencial) {
        Publicacao p = em.find(Publicacao.class, id);
        if (p != null) {
            p.setConfidencial(confidencial);
            sendNotifications(p, "Publicacao com Visibilidade Alterada");
        }
    }

   public List<Publicacao> pesquisaAvancadaJPQL(
            String autor,
            String titulo,
            String areaCientifica,
            String tags,
            String keywords,
            LocalDate dataInicio,
            LocalDate dataFim,
            String username,
            String role,
            String orderBy
    ) {
        boolean isGestor = "Administrador".equalsIgnoreCase(role) || "Responsavel".equalsIgnoreCase(role);

        // 1. Construção da Query Base com JOINS necessários
        StringBuilder jpql = new StringBuilder(
                "SELECT DISTINCT p FROM Publicacao p " +
                "LEFT JOIN p.autores a " +
                "LEFT JOIN p.tags t " +
                "LEFT JOIN p.palavrasChave pc " + // Novo Join para a ElementCollection
                "WHERE 1=1"
        );

        // --- FILTROS ---

        if (autor != null && !autor.isBlank()) {
            jpql.append(" AND LOWER(a.username) LIKE :autor");
        }
        if (titulo != null && !titulo.isBlank()) {
            jpql.append(" AND LOWER(p.titulo) LIKE :titulo");
        }
        if (areaCientifica != null && !areaCientifica.isBlank()) {
            jpql.append(" AND LOWER(p.areaCientifica) LIKE :areaCientifica");
        }
        if (tags != null && !tags.isBlank()) {
            jpql.append(" AND LOWER(t.nome) IN :tags");
        }
        // CORREÇÃO KEYWORDS: Usamos o alias 'pc' do JOIN
        if (keywords != null && !keywords.isBlank()) {
            jpql.append(" AND LOWER(pc) LIKE :keywords"); 
        }
        if (dataInicio != null) {
            jpql.append(" AND p.dataPublicacao >= :dataInicio");
        }
        if (dataFim != null) {
            jpql.append(" AND p.dataPublicacao <= :dataFim");
        }
        if (!isGestor) {
            jpql.append(" AND (p.confidencial = false OR a.username = :username)");
        }

        // --- ORDENAÇÃO SQL (Apenas Data é segura com DISTINCT) ---
        if (orderBy == null || orderBy.isBlank() || "recentes".equals(orderBy)) {
            jpql.append(" ORDER BY p.dataPublicacao DESC");
        } else if ("antigas".equals(orderBy)) {
            jpql.append(" ORDER BY p.dataPublicacao ASC");
        }
        // Nota: Outras ordenações (rating, comentarios) são feitas em Java abaixo

        TypedQuery<Publicacao> query = em.createQuery(jpql.toString(), Publicacao.class);

        // --- INJEÇÃO DE PARÂMETROS ---

        if (autor != null && !autor.isBlank()) query.setParameter("autor", "%" + autor.toLowerCase() + "%");
        if (titulo != null && !titulo.isBlank()) query.setParameter("titulo", "%" + titulo.toLowerCase() + "%");
        if (areaCientifica != null && !areaCientifica.isBlank()) query.setParameter("areaCientifica", "%" + areaCientifica.toLowerCase() + "%");
        
        if (tags != null && !tags.isBlank()) {
             List<String> listaTags = Arrays.stream(tags.split(",")).map(String::trim).map(String::toLowerCase).collect(Collectors.toList());
             query.setParameter("tags", listaTags);
        }
        
        if (keywords != null && !keywords.isBlank()) query.setParameter("keywords", "%" + keywords.toLowerCase() + "%");
        
        if (dataInicio != null) query.setParameter("dataInicio", dataInicio);
        if (dataFim != null) query.setParameter("dataFim", dataFim);
        
        if (!isGestor) query.setParameter("username", username);

        // 2. Executar Query
        List<Publicacao> results = query.getResultList();

        // 3. Inicializar Lazy Loading (Necessário para DTO e Ordenação Java)
        results.forEach(p -> {
            Hibernate.initialize(p.getAutores());     // Corrige desaparecimento das fotos
            Hibernate.initialize(p.getRatings());     // Necessário para média
            Hibernate.initialize(p.getComentarios()); // Necessário para contagem
            Hibernate.initialize(p.getTags());
            Hibernate.initialize(p.getPalavrasChave());
        });

        // 4. ORDENAÇÃO EM JAVA (Resolve o Erro 500 do PostgreSQL)
        if (orderBy != null) {
            switch (orderBy) {
                case "comentarios":
                    results.sort((p1, p2) -> Integer.compare(p2.getComentarios().size(), p1.getComentarios().size()));
                    break;
                case "votos":
                    results.sort((p1, p2) -> Integer.compare(p2.getRatings().size(), p1.getRatings().size()));
                    break;
                case "rating":
                    results.sort((p1, p2) -> Double.compare(p2.getMediaRatings(), p1.getMediaRatings()));
                    break;
                // 'recentes' e 'antigas' já foram tratados no SQL
            }
        }

        return results;
    }

    public void associarAutor(Long idPublicacao, String usernameAutor) {
        Publicacao p = em.find(Publicacao.class, idPublicacao);
        if (p == null)
            throw new EntityNotFoundException("Publicação não encontrada.");

        User u = em.find(User.class, usernameAutor);
        if (u == null) {
            // Esta mensagem é a que queremos ver no frontend
            throw new EntityNotFoundException("Utilizador com username '" + usernameAutor + "' não encontrado.");
        }

        if (p.getAutores().contains(u)) {
            throw new IllegalArgumentException("O utilizador '" + usernameAutor + "' já é autor desta publicação.");
        }

        p.addAutor(u);
    }

    public void desassociarAutor(Long idPublicacao, String usernameAutor) {
        Publicacao p = em.find(Publicacao.class, idPublicacao);
        if (p == null)
            throw new EntityNotFoundException("Publicação não encontrada.");

        User u = em.find(User.class, usernameAutor);
        if (u == null)
            throw new EntityNotFoundException("Utilizador não encontrado.");

        if (!p.getAutores().contains(u)) {
            throw new IllegalArgumentException("Este utilizador não é autor desta publicação.");
        }

        if (p.getAutores().size() <= 1) {
            throw new IllegalStateException("A publicação tem de ter pelo menos um autor.");
        }

        p.removeAutor(u);
    }

    public void update(Long id, PublicacaoDetailDTO pDTO, String usernameLogado, String roleLogado)
            throws OptimisticLockException, SecurityException {
        Publicacao p = em.find(Publicacao.class, id);
        if (p == null)
            throw new EntityNotFoundException("Publicação com ID " + id + " não encontrada.");

        boolean isAutor = p.getAutores().stream().anyMatch(a -> a.getUsername().equals(usernameLogado));
        boolean isGestor = "Administrador".equalsIgnoreCase(roleLogado) || "Responsavel".equalsIgnoreCase(roleLogado);

        if (!isAutor && !isGestor) {
            throw new SecurityException("Não tem permissão para editar esta publicação.");
        }

        if (pDTO.getVersion() < p.getVersion()) {
            throw new OptimisticLockException("Conflito de edição: a publicação foi alterada por outro utilizador.");
        }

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
        sendNotifications(p, "Publicação Editada");

        User editor = em.find(User.class, usernameLogado);
        if (editor != null) {
            activityLogBean.create(editor, "EDICAO", "Editou a publicação: " + p.getTitulo(), p);
        }
    }

    public void adicionarRating(Long idPublicacao, int valor, String username) {
        if (valor < 1 || valor > 5)
            throw new IllegalArgumentException("O rating deve ser entre 1 e 5.");

        Publicacao p = em.find(Publicacao.class, idPublicacao);
        if (p == null)
            throw new EntityNotFoundException("Publicação não encontrada.");

        User u = em.find(User.class, username);
        if (u == null)
            throw new EntityNotFoundException("Utilizador não encontrado.");

        Hibernate.initialize(p.getRatings()); // Garantir que a lista está carregada

        Rating ratingExistente = p.getRatings().stream()
                .filter(r -> r.getUser().getUsername().equals(username))
                .findFirst()
                .orElse(null);

        if (ratingExistente != null) {
            ratingExistente.setRating(valor);
            em.merge(ratingExistente);
        } else {
            Rating novoRating = new Rating(valor, u, p);
            p.getRatings().add(novoRating);
            em.persist(novoRating);
        }
    }

    private void sendNotifications(Publicacao publicacao, String evento) {
        // AJUSTE ISTO: O endereço base do teu Frontend Nuxt
        final String FRONTEND_BASE_URL = "http://localhost:3000/publicacoes/";

        // Loop pelas tags da publicação
        for (Tag tag : publicacao.getTags()) {

            // Loop pelos subscritores dessa tag
            for (User subscriber : tag.getUsers()) {

                // --- INÍCIO DA CONSTRUÇÃO DO EMAIL ---
                String subject = String.format("[DAE] Notificação: %s (Tag: %s)", evento, tag.getNome());

                // Criar o Link Direto: ex: http://localhost:3000/publicacoes/15
                String linkDireto = FRONTEND_BASE_URL + publicacao.getId();

                StringBuilder body = new StringBuilder();
                body.append("Olá ").append(subscriber.getName()).append(",\n\n");

                body.append("A seguinte publicação sofreu alterações recentes:\n");
                body.append("--------------------------------------------------\n");
                body.append("Título:   ").append(publicacao.getTitulo()).append("\n");
                body.append("Tag:      ").append(tag.getNome()).append("\n");
                body.append("Evento:   ").append(evento).append("\n");
                body.append("--------------------------------------------------\n\n");

                body.append("Clica no link abaixo para veres os detalhes:\n");
                body.append(linkDireto).append("\n\n"); // <--- O LINK AQUI

                body.append("Cumprimentos,\nEquipa de Gestão de Publicações");
                // --- FIM DA CONSTRUÇÃO ---

                // Envia o email
                emailBean.send(subscriber.getEmail(), subject, body.toString());
            }
        }
    }
}