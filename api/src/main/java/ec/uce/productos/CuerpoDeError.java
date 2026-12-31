package ec.uce.productos;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
//errores que genere el servidor
@Provider
public class CuerpoDeError implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        int estado = response.getStatus();
        if (estado >= 400 && !(response.getEntity() instanceof Respuesta)) {
            Response.Status tipo = Response.Status.fromStatusCode(estado);
            String mensaje = estado == 400 ? "La petición no es válida: revise el JSON y los tipos de datos"
                    : tipo != null ? tipo.getReasonPhrase() : "Error";
            response.setEntity(Respuesta.error(mensaje, null), null, MediaType.APPLICATION_JSON_TYPE);
        }
    }
}
