package ec.uce.productos;

import java.util.List;

import io.quarkus.panache.common.Sort;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoResource {

    @GET
    public Respuesta listar() {
        List<Producto> productos = Producto.listAll(Sort.by("id"));
        return Respuesta.ok(productos);
    }

    @GET
    @Path("/{id}")
    public Respuesta consultar(@PathParam("id") Long id) {
        return Respuesta.ok(buscar(id));
    }

    @POST
    @Transactional
    public Response crear(@Valid @NotNull(message = "el cuerpo es obligatorio") ProductoRequest datos,
                          @Context UriInfo uriInfo) {
        Producto producto = new Producto();
        datos.copiarEn(producto);
        producto.persist();
        return Response.created(uriInfo.getAbsolutePathBuilder().path(producto.id.toString()).build())
                .entity(Respuesta.ok(producto))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Respuesta actualizar(@PathParam("id") Long id,
                                @Valid @NotNull(message = "el cuerpo es obligatorio") ProductoRequest datos) {
        Producto producto = buscar(id);
        datos.copiarEn(producto);
        return Respuesta.ok(producto);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Respuesta eliminar(@PathParam("id") Long id) {
        Producto producto = buscar(id);
        producto.delete();
        return Respuesta.ok(producto);
    }

    private Producto buscar(Long id) {
        Producto producto = Producto.findById(id);
        if (producto == null) {
            throw new ProductoNoEncontrado(id);
        }
        return producto;
    }
}
