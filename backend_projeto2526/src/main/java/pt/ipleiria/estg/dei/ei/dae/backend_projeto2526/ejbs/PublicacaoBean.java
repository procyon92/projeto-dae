package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.annotation.Resource;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos.PublicacaoDetailDTO;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.TipoPublicacao;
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
    public void create(String titulo, LocalDate data, TipoPublicacao tipo, String resumo, String palavrasChave, boolean confidencial, String usernameLogado, String areaCientifica) {

        // 1. Validação manual programática (Defesa do Domínio)
        if (data != null && data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data da publicação não pode ser futura.");
        }

        // 2. Criar a instância
        Publicacao publicacao = new Publicacao(titulo, data, tipo, resumo, palavrasChave, confidencial, areaCientifica);

        // 3. REGRA CRÍTICA: Associar o criador como autor para não violar o @NotEmpty
        pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User autor = em.find(pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User.class, usernameLogado);
        if (autor == null) {
            throw new EntityNotFoundException("Utilizador não encontrado para associar como autor.");
        }
        publicacao.getAutores().add(autor);

        em.persist(publicacao);
    }

    // Procurar por ID
    public Publicacao find(Long id) {
        return em.find(Publicacao.class, id);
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
        if (!isAutor && !sessionContext.isCallerInRole("Responsavel")) {
            throw new SecurityException("Não tem permissões para remover esta publicação.");
        }

        // 4. Se passou as verificações, remove
        em.remove(publicacao);
    }

    // EP14: Listar Publicações Ativas/Públicas com Paginação
    public List<Publicacao> getAll(int page, int size) {
        return em.createQuery("SELECT p FROM Publicacao p WHERE p.confidencial = false ORDER BY p.dataPublicacao DESC", Publicacao.class)
                .setFirstResult((page - 1) * size) // Lógica de paginação
                .setMaxResults(size)
                .getResultList();
    }

    // EP16: Consultar "Minhas Publicações"
    public List<Publicacao> getPublicacoesByAutor(String username) {
        return em.createQuery("SELECT p FROM Publicacao p JOIN p.autores a WHERE a.username = :username", Publicacao.class)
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
            p.getTags().clear();
            for (TagDTO tagDTO : pDTO.getTags()) {
                // Importante: Tag deve ser a tua Entidade
                Tag t = em.find(Tag.class, tagDTO.getId());
                if (t != null) {
                    p.getTags().add(t);
                }
            }
        }

        em.merge(p);
        em.flush(); // Gatilho para o OptimisticLockException
    }
}