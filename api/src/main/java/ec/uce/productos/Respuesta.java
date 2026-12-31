package ec.uce.productos;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;


@JsonInclude(JsonInclude.Include.NON_NULL)
public record Respuesta(Instancia instancia, Object datos, String error, List<String> detalles) {

    public static Respuesta ok(Object datos) {
        return new Respuesta(Instancia.actual(), datos, null, null);
    }

    public static Respuesta error(String mensaje, List<String> detalles) {
        return new Respuesta(Instancia.actual(), null, mensaje, detalles);
    }
}
