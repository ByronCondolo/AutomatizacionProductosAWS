package ec.uce.productos;

import io.quarkus.vertx.http.runtime.filters.Filters;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

@ApplicationScoped
public class CabecerasInstancia {

    void registrar(@Observes Filters filtros) {
        Instancia instancia = Instancia.actual();
        filtros.register(contexto -> {
            contexto.response()
                    .putHeader("Hostname de la Instancia", instancia.hostname())
                    .putHeader("IP de la Instancia", instancia.ip());
            contexto.next();
        }, 100);
    }
}
