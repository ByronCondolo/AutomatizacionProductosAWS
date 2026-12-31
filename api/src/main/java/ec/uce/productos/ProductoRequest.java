package ec.uce.productos;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

//restricciones de validacion para los campos del producto
public record ProductoRequest(
        @NotBlank(message = "es obligatorio") @Size(max = 100, message = "máximo 100 caracteres") String nombre,
        @Size(max = 255, message = "máximo 255 caracteres") String descripcion,
        @NotBlank(message = "es obligatoria") @Size(max = 50, message = "máximo 50 caracteres") String categoria,
        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0", message = "no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "máximo 8 enteros y 2 decimales") BigDecimal precio,
        @NotNull(message = "es obligatorio") @Min(value = 0, message = "no puede ser negativo") Integer stock) {

    void copiarEn(Producto p) {
        p.nombre = nombre.trim();
        p.descripcion = descripcion;
        p.categoria = categoria.trim();
        p.precio = precio;
        p.stock = stock;
    }
}
