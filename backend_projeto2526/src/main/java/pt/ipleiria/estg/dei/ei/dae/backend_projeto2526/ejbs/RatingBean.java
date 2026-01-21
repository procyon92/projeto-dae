package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Rating;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.entities.Tag;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.MyEntityNotFoundException;

@Stateless
public class RatingBean {

    @PersistenceContext
    private EntityManager em;

    @EJB
    private UserBean userBean;

    @EJB
    private PublicacaoBean publicacaoBean;

    //region CRUD Operations

    //region Create a New Rating
    public void create(int value, String username, long id) throws MyEntityNotFoundException {
        var author = userBean.find(username);
        if  (author == null) {
            throw new MyEntityNotFoundException("Author with username '" + username + "' not found");
        }

        var publicacao = publicacaoBean.find(id);
        if (publicacao == null) {
            throw new MyEntityNotFoundException("Publicacao with id '" + id + "' not found");
        }

        Rating rating = new Rating(value, author, publicacao);
        em.persist(rating);
    }
    //endregion

    //region Read an Existing Rating
    public Rating find(int id) throws MyEntityNotFoundException {
        Rating rating = em.find(Rating.class, id);
        if (rating == null) {
            throw new MyEntityNotFoundException("Rating with id '" + id + "' not found");
        }
        return rating;
    }

    public Rating findExisting(String username, long publicacaoId) throws MyEntityNotFoundException {
        try {
            return em.createQuery(
                            "SELECT r FROM Rating r " +
                                    "WHERE r.user.username = :username " +
                                    "AND r.publicacao.id = :publicacaoId",
                            Rating.class)
                    .setParameter("username", username)
                    .setParameter("publicacaoId", publicacaoId)
                    .getSingleResult();

        } catch (Exception e) {
            throw new MyEntityNotFoundException(
                    "Rating not found for user " + username +
                            " and publication " + publicacaoId
            );
        }
    }
    //endregion

    //region Edit an Existing Rating
    public Rating edit(int id, int value) throws MyEntityNotFoundException {
        Rating rating = find(id);
        if (rating == null) {
            throw new MyEntityNotFoundException("Rating with id '" + id + "' not found");
        }
        em.lock(rating, LockModeType.OPTIMISTIC);
        rating.setRating(value);
        return rating;
    }
    //endregion

    //region Delete an Existing Rating
    public void delete(int id) throws MyEntityNotFoundException {
        Rating rating = find(id);
        if (rating == null) {
            throw new MyEntityNotFoundException("Rating with id '" + id + "' not found");
        }
        em.remove(rating);
    }
    //endregion

    //endregion
}
