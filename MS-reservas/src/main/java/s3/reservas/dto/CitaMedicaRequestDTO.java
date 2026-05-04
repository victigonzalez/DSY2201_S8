package s3.reservas.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitaMedicaRequestDTO {

	@NotBlank(message = "El nombre del paciente es obligatorio")
	@Size(min = 3, max = 100, message = "El nombre del paciente debe tener entre 3 y 100 caracteres")
	private String paciente;

	@NotBlank(message = "El nombre del médico es obligatorio")
	@Size(min = 3, max = 100, message = "El nombre del médico debe tener entre 3 y 100 caracteres")
	private String medico;

	@NotNull(message = "La fecha es obligatoria")
	@FutureOrPresent(message = "La fecha debe ser hoy o en el futuro")
	private LocalDate fecha;

	@NotNull(message = "La hora es obligatoria")
	private LocalTime hora;
}
