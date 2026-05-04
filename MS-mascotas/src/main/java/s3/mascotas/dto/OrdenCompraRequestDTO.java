package s3.mascotas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdenCompraRequestDTO {

	@NotBlank(message = "El nombre del producto es obligatorio")
	@Size(min = 3, max = 150, message = "El producto debe tener entre 3 y 150 caracteres")
	private String producto;

	@NotBlank(message = "La categoría (ej. Perro, Gato) es obligatoria")
	@Size(min = 2, max = 50, message = "La categoría debe tener entre 2 y 50 caracteres")
	private String categoria;

	@NotNull(message = "La cantidad es obligatoria")
	@Min(value = 1, message = "La cantidad mínima debe ser 1")
	private Integer cantidad;

	@NotNull(message = "El precio unitario es obligatorio")
	@Min(value = 1, message = "El precio unitario debe ser mayor a 0")
	private Integer precioUnitario;
}
