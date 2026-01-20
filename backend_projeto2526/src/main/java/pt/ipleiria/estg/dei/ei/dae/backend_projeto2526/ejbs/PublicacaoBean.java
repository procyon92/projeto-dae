package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.annotation.Resource;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Hibernate;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PublicacaoDetailDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Tag;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.TipoPublicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;

import java.time.LocalDate;
import java.util.List;

@Stateless
public class PublicacaoBean {

    @PersistenceContext
    private EntityManager em;

    @Resource
    private SessionContext sessionContext;

    // Criar uma nova publicação
    // EP13: Criar uma nova publicação com associação automática do autor
    public void create(String titulo, String dataStr, TipoPublicacao tipo, String resumo, List<String> palavrasChave, boolean confidencial, String usernameLogado, String areaCientifica) {

        // 1. Converter a String para LocalDate
        // Assume o formato ISO (yyyy-MM-dd), ex: "2024-01-16"
        LocalDate data = LocalDate.parse(dataStr);

        // 2. Validação manual programática
        if (data != null && data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data da publicação não pode ser futura.");
        }

        // 3. Criar a instância (Passas a 'data' já convertida para o construtor)
        Publicacao publicacao = new Publicacao(titulo, data, tipo, resumo, palavrasChave, confidencial, areaCientifica);

        // 3. REGRA CRÍTICA: Associar o criador como autor para não violar o @NotEmpty
        User autor = em.find(pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User.class, usernameLogado);
        if (autor == null) {
            throw new EntityNotFoundException("Utilizador não encontrado para associar como autor.");
        }
        publicacao.getAutores().add(autor);

        em.persist(publicacao);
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

    public void delete(Long id) throws SecurityException {
        Publicacao publicacao = em.find(Publicacao.class, id);

        if (publicacao == null) {
            return; // Ou podes lançar uma exceção de "Não encontrado"
        }

        // 1. Quem está a tentar apagar?
        String usernameLogado = sessionContext.getCallerPrincipal().getName();

        // 2. Verificar se o utilizador é um dos autores
        boolean isAutor = publicacao.getAutores().stream()
                .anyMatch(a -> a.getUsername().equals(usernameLogado));

        // 3. Regra de Ouro: Se não for autor E não for Administrador/Responsável, nega o acesso
        if (!isAutor && !sessionContext.isCallerInRole("Administrador")) {
            throw new SecurityException("Não tem permissões para remover esta publicação.");
        }

        // 4. Se passou as verificações, remove
        em.remove(publicacao);
    }

    // EP14: Listar Publicações Ativas/Públicas com Paginação
    public List<Publicacao> getAll(int page, int size, String username) {
        return em.createQuery(
                        "SELECT DISTINCT p FROM Publicacao p " +
                                "LEFT JOIN FETCH p.autores " + // Isto "acorda" os autores
                                "WHERE p.confidencial = false OR EXISTS (SELECT a FROM p.autores a WHERE a.username = :username) " +
                                "ORDER BY p.dataPublicacao DESC", Publicacao.class)
                .setParameter("username", username)
                .setFirstResult((page - 1) * size)
                .setMaxResults(size)
                .getResultList();
    }

    public Publicacao findWithDetails(long id) {
        var publicacao = em.find(Publicacao.class, id);
        if (publicacao != null) {
            // Força o carregamento das coleções LAZY antes de fechar a transação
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
                                "LEFT JOIN FETCH p.comentarios " + // <--- O SEGREDO ESTÁ AQUI
                                "JOIN p.autores a WHERE a.username = :username",
                        Publicacao.class)
                .setParameter("username", username)
                .getResultList();
    }

    // EP19: Consultar Publicações Confidenciais (Apenas para Responsáveis)
    public List<Publicacao> getConfidenciais() {
        return em.createQuery("SELECT p FROM Publicacao p WHERE p.confidencial = true", Publicacao.class)
                .getResultList();
    }

    // EP18: Alterar Visibilidade
    public void updateVisibility(Long id, boolean confidencial) {
        Publicacao p = em.find(Publicacao.class, id);
        if (p != null) {
            p.setConfidencial(confidencial);
        }
    }

    public void update(Long id, PublicacaoDetailDTO pDTO, String usernameLogado)
            throws OptimisticLockException, SecurityException {

        Publicacao p = em.find(Publicacao.class, id);
        if (p == null) {
            throw new EntityNotFoundException("Publicação com ID " + id + " não encontrada.");
        }

        // SEGURANÇA: Verificar se é Autor ou Responsável
        boolean isAutor = p.getAutores().stream()
                .anyMatch(a -> a.getUsername().equals(usernameLogado));

        if (!isAutor && !sessionContext.isCallerInRole("Responsavel")) {
            throw new SecurityException("Não tem permissão para editar esta publicação.");
        }

        // LOCK OTIMISTA
        if (pDTO.getVersion() < p.getVersion()) {
            throw new OptimisticLockException("Conflito de edição: a publicação foi alterada por outro utilizador.");
        }

        // ATUALIZAÇÃO DOS CAMPOS
        p.setTitulo(pDTO.getTitulo());
        p.setResumo(pDTO.getResumo());
        p.setPalavrasChave(pDTO.getPalavrasChave());
        p.setConfidencial(pDTO.isConfidencial());
        p.setTipo(pDTO.getTipo());

        // 5. ATUALIZAÇÃO DE RELAÇÕES (Tags)
        // Certifica-te que o PublicacaoDetailDTO tem um getTags() que devolve List<TagDTO>
        if (pDTO.getTags() != null) {
            p.getTags().clear(); // Remove as associações antigas

            for (String tagName : pDTO.getTags()) { // O DTO traz Strings (nomes das tags)
                // Procuramos a entidade Tag na base de dados pelo NOME
                Tag t = em.createQuery("SELECT t FROM Tag t WHERE t.nome = :nome", Tag.class)
                        .setParameter("nome", tagName)
                        .getSingleResult();

                if (t != null) {
                    p.getTags().add(t);
                }
            }
        }

        em.merge(p);
        em.flush(); // Gatilho para o OptimisticLockException
    }
}