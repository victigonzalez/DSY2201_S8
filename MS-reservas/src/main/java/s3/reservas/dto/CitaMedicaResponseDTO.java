package s3.reservas.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.hateoas.RepresentationModel;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CitaMedicaResponseDTO extends RepresentationModel<CitaMedicaResponseDTO> {

	private Long id;

	private String paciente;

	private String medico;

	private LocalDate fecha;

	private LocalTime hora;

	private String estado;
}
