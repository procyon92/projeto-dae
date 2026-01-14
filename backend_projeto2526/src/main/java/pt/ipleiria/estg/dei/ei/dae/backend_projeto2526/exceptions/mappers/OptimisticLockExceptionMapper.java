package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.mappers;

import jakarta.persistence.OptimisticLockException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.logging.Logger;

@Provider // [cite: 377, 395]
public class OptimisticLockExceptionMapper implements ExceptionMapper<OptimisticLockException> {
    private static final Logger logger = Logger.getLogger(OptimisticLockExceptionMapper.class.getCanonicalName());

    @Override
    public Response toResponse(OptimisticLockException e) {
        String errorMsg = "Conflito de edição: Outro utilizador atualizou esta publicação. Por favor, recarregue a página.";
        logger.warning(errorMsg); // [cite: 385]

        return Response.status(Response.Status.CONFLICT) // Erro 409 [cite: 386]
                .entity(errorMsg)
                .type(MediaType.TEXT_PLAIN)
                .build();
    }
}
