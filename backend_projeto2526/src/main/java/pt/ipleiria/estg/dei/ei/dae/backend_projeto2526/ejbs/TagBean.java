package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.validation.ConstraintViolationException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Publicacao;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Tag;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.User;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyConstraintViolationException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityExistsException;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;

import java.util.List;

@Stateless
public class TagBean {

    @PersistenceContext
    private EntityManager em;

    @EJB
    private UserBean userBean;

    @EJB
    private PublicacaoBean publicacaoBean;

    //region CRUD Operations
    //region Create a New Tag
    public void create(String nome) throws MyEntityExistsException {
        if(exists(nome)){
            throw new MyEntityExistsException(
                    "Tag with name '" + nome + "'already exists"
            );
        }
        Tag tag = new Tag(nome);
        em.persist(tag);
    }
    //endregion

    //region Read an Existing Tag
    public List<Tag>  findAll() {
        return em.createQuery("SELECT t FROM Tag t ORDER BY t.nome ASC", Tag.class)
                .getResultList();
    }

    public Tag findByName(String nome) throws MyEntityNotFoundException {
        Tag tag = em.createQuery("SELECT t FROM Tag t WHERE t.nome = :nome", Tag.class)
                .setParameter("nome", nome)
                .getSingleResult();
        if(tag ==null){
            throw new MyEntityNotFoundException("Tag with name '"+ nome + "' not found");
        }
        return tag;
    }

    public Tag findById(int id) throws MyEntityNotFoundException {
        Tag tag = em.find(Tag.class, id);
        if(tag ==null){
            throw new MyEntityNotFoundException("Tag with id '"+ id + "' not found");
        }
        return tag;
    }
    //endregion

    //region Edit an existing Tag
    public Tag update(String nomeOld, String nomeNew) throws MyEntityNotFoundException {
        Tag tag = this.findByName(nomeOld);
        if(tag == null){
            throw new MyEntityNotFoundException("Tag with name '"+ nomeOld + "' not found");
        }
        em.lock(tag, LockModeType.OPTIMISTIC);
        tag.setNome(nomeNew);
        return tag;
    }
    //endregion

    //region Delete an existing Tag
    public void delete (int id) throws MyEntityNotFoundException, MyConstraintViolationException, MyEntityExistsException {
        Tag tag = this.findById(id);
        if(tag == null){
            throw new MyEntityNotFoundException("Tag with id '"+ id + "' not found");
        }
        if(!tag.getPublicacoes().isEmpty()){
            throw new MyEntityExistsException("A tag não pode ser removida pois está a ser utilizada por publicações.");
        }
        try{
            em.remove(tag);
        }catch(ConstraintViolationException e){
            throw new MyConstraintViolationException(e);
        }
    }
    //endregion
    //endregion

    public boolean exists(String nome) {
        Query query = em.createQuery(
                "SELECT COUNT(t.nome) FROM Tag t WHERE t.nome = :nome",
                Long.class
        );
        query.setParameter("nome", nome);
        return (Long)query.getSingleResult() > 0L;
    }

    public void associateTagUser(int id, String username) throws MyEntityNotFoundException {
        User user = userBean.find(username);
        if (user == null){
            throw new MyEntityNotFoundException("User with username '"+ username + "' not found");
        }

        Tag tag = findById(id);
        if (tag == null){
            throw new MyEntityNotFoundException("Tag with id '"+ id + "' not found");
        }

        em.lock(tag, LockModeType.OPTIMISTIC);
        tag.addUser(user);
    }

    public void dissociateTagUser(int id, String username) throws MyEntityNotFoundException {
        User user = userBean.find(username);
        if (user == null){
            throw new MyEntityNotFoundException("User with username '"+ username + "' not found");
        }

        Tag tag = findById(id);
        if (tag == null){
            throw new MyEntityNotFoundException("Tag with id '"+ id + "' not found");
        }

        em.lock(tag, LockModeType.OPTIMISTIC);
        tag.removeUser(user);
    }

    public void associateTagPublicacao(int id, long publicacaoId) throws MyEntityNotFoundException {
        Tag tag = findById(id);
        if (tag == null){
            throw new MyEntityNotFoundException("Tag with id '"+ id + "' not found");
        }

        Publicacao publicacao = publicacaoBean.find(publicacaoId);
        if (publicacao == null){
            throw new MyEntityNotFoundException("Publication with id '"+ id + "' not found");
        }

        em.lock(tag, LockModeType.OPTIMISTIC);
        publicacao.addTag(tag);
    }

    public void dissociateTagPublicacao(int id, long publicacaoId) throws MyEntityNotFoundException {
        Tag tag = findById(id);
        if (tag == null){
            throw new MyEntityNotFoundException("Tag with id '"+ id + "' not found");
        }

        Publicacao publicacao = publicacaoBean.find(publicacaoId);
        if (publicacao == null){
            throw new MyEntityNotFoundException("Publication with id '"+ id + "' not found");
        }

        em.lock(tag, LockModeType.OPTIMISTIC);
        publicacao.removeTag(tag);
    }
}
