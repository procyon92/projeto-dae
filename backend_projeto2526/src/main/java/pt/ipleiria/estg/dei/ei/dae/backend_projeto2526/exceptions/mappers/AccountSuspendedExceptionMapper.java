package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.AccountSuspendedException;

import java.util.logging.Logger;

@Provider // Obrigatório para o servidor de aplicações descobrir esta classe
public class AccountSuspendedExceptionMapper implements ExceptionMapper<AccountSuspendedException> {

    private static final Logger logger = Logger.getLogger(AccountSuspendedExceptionMapper.class.getCanonicalName());

    @Override
    public Response toResponse(AccountSuspendedException e) {
        String errorMsg = e.getMessage();
        logger.warning("Acesso negado (Conta Suspensa): " + errorMsg);
        
        return Response.status(Response.Status.FORBIDDEN) // HTTP 403
                .entity(errorMsg) // Envia a mensagem definida no UserBean para o Frontend
                .build();
    }
}