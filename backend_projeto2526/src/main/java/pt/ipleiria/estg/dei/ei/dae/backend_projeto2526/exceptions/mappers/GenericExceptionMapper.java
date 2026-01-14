package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.exceptions.mappers;

import jakarta.json.Json;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.logging.Level;
import java.util.logging.Logger;

@Provider // Regista o mapper
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    // Logger para registar o erro completo no servidor (ex: na consola do WildFly/Payara)
    private static final Logger logger = Logger.getLogger(GenericExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {

        // 1. REGISTAR O ERRO COMPLETO NO LOG DO SERVIDOR
        // Isto é crucial para depuração (debug)
        logger.log(Level.SEVERE, "Erro inesperado apanhado pelo GenericExceptionMapper: ", exception);

        // 2. ENVIAR UMA RESPOSTA GENÉRICA E SEGURA AO CLIENTE
        // Envia uma resposta 500 Internal Server Error
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Json.createObjectBuilder()
                        // Mensagem genérica. Nunca enviar exception.getMessage()!
                        .add("error", "Ocorreu um erro interno inesperado no servidor.")
                        .build())
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
