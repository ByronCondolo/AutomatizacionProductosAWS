package ec.uce.productos;

import java.util.List;

import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
//errores del json
public class Errores {

    private static final Logger LOG = Logger.getLogger(Errores.class);

    @ServerExceptionMapper
    public Response noEncontrado(ProductoNoEncontrado e) {
        return respuesta(404, e.getMessage(), null);
    }

    @ServerExceptionMapper
    public Response validacion(ConstraintViolationException e) {
        List<String> detalles = e.getConstraintViolations().stream()
                .map(v -> {
                    String ruta = v.getPropertyPath().toString();
                    return ruta.substring(ruta.lastIndexOf('.') + 1) + ": " + v.getMessage();
                })
                .sorted()
                .toList();
        return respuesta(400, "Datos no válidos", detalles);
    }

    @ServerExceptionMapper
    public Response baseDeDatos(PersistenceException e) {
        LOG.error("Error de base de datos", e);
        return respuesta(500, "Error al acceder a la base de datos", null);
    }

    private Response respuesta(int estado, String mensaje, List<String> detalles) {
        return Response.status(estado)
                .type(MediaType.APPLICATION_JSON)
                .entity(Respuesta.error(mensaje, detalles))
                .build();
    }
}
