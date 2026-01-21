package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Comentario;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;

@Stateless
public class ComentarioBean {

    @PersistenceContext
    private EntityManager em;

    @EJB
    private UserBean userBean;

    @EJB
    private PublicacaoBean publicacaoBean;

    //region CRUD Operations

    //region Create a New Comentario
    public void create(String text, String username, long id) throws MyEntityNotFoundException {
        var author = userBean.find(username);
        if  (author == null) {
            throw new MyEntityNotFoundException("Author with username '" + username + "' not found");
        }

        var publicacao = publicacaoBean.find(id);
        if (publicacao == null) {
            throw new MyEntityNotFoundException("Publicacao with id '" + id + "' not found");
        }

        Comentario comentario = new Comentario(text, author, publicacao);
        em.persist(comentario);
    }
    //endregion

    //region Read an Existing Comentario
    public Comentario find(int id) throws MyEntityNotFoundException {
        Comentario comentario = em.find(Comentario.class, id);
        if (comentario == null) {
            throw new MyEntityNotFoundException("Comentario with id '" + id + "' not found");
        }
        return comentario;
    }
    //endregion

    //region Edit an Existing Comentario
    public Comentario edit(int id, String text) throws MyEntityNotFoundException {
        Comentario comentario = find(id);
        if(comentario == null){
            throw new MyEntityNotFoundException("Comentario with id '" + id + "' not found");
        }
        em.lock(comentario, LockModeType.OPTIMISTIC);
        comentario.setTexto(text);
        return comentario;
    }

    public Comentario setVisibility(int id, boolean visible) throws MyEntityNotFoundException {
        Comentario comentario = find(id);
        if(comentario == null){
            throw new MyEntityNotFoundException("Comentario with id '" + id + "' not found");
        }
        em.lock(comentario, LockModeType.OPTIMISTIC);
        comentario.setVisibilidade(visible);
        return comentario;
    }
    //endregion

    //region Delete an Existing Comentario
    public void delete(int id) throws MyEntityNotFoundException {
        Comentario comentario = find(id);
        if(comentario == null){
            throw new MyEntityNotFoundException("Comentario with id '" + id + "' not found");
        }
        em.remove(comentario);
    }
    //endregion

    //endregion
}
