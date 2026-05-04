package s3.mascotas.dto;

import org.springframework.hateoas.RepresentationModel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrdenCompraResponseDTO extends RepresentationModel<OrdenCompraResponseDTO> {

	private Long id;

	private String producto;

	private String categoria;

	private Integer cantidad;

	private Integer precioUnitario;

	private Integer total;

	private String estado;
}
