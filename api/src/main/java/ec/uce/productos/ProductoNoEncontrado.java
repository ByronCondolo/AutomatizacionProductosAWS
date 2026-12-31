package ec.uce.productos;

public class ProductoNoEncontrado extends RuntimeException {

    public ProductoNoEncontrado(Long id) {
        super("No existe el producto con id " + id);
    }
}
