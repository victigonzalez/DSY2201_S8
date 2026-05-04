package s3.reservas.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import s3.reservas.dto.CitaMedicaRequestDTO;
import s3.reservas.dto.CitaMedicaResponseDTO;
import s3.reservas.service.CitaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/citas")
public class CitaController {

	private final CitaService citaService;

	public CitaController(CitaService citaService) {

		this.citaService = citaService;
	}

	@GetMapping
	public ResponseEntity<List<CitaMedicaResponseDTO>> obtenerTodas() {

		List<CitaMedicaResponseDTO> citas = citaService.obtenerTodas();
		citas.forEach(this::agregarLinks);
		return ResponseEntity.ok(citas);
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {

		CitaMedicaResponseDTO cita = citaService.obtenerPorId(id);

		if (cita == null) {

			return ResponseEntity.notFound().build();
		}

		agregarLinks(cita);
		return ResponseEntity.ok(cita);
	}

	@GetMapping("/buscar-parcial")
	public ResponseEntity<List<CitaMedicaResponseDTO>> buscarPorMedicoParcial(@RequestParam String medico) {

		List<CitaMedicaResponseDTO> citas = citaService.buscarPorMedicoParcial(medico);
		citas.forEach(this::agregarLinks);
		return ResponseEntity.ok(citas);
	}

	@GetMapping("/disponibilidad")
	public ResponseEntity<List<LocalTime>> consultarDisponibilidad(
			@RequestParam String medico,
			@RequestParam LocalDate fecha) {

		List<LocalTime> disponibles = citaService.consultarDisponibilidad(medico, fecha);
		return ResponseEntity.ok(disponibles);
	}

	@GetMapping("/jpql/activas")
	public ResponseEntity<List<CitaMedicaResponseDTO>> obtenerActivasJPQL() {

		List<CitaMedicaResponseDTO> citas = citaService.obtenerCitasActivasJPQL();
		citas.forEach(this::agregarLinks);
		return ResponseEntity.ok(citas);
	}

	@GetMapping("/jpql/medico")
	public ResponseEntity<List<CitaMedicaResponseDTO>> buscarPorMedicoJPQL(@RequestParam String medico) {

		List<CitaMedicaResponseDTO> citas = citaService.buscarPorMedicoJPQL(medico);
		citas.forEach(this::agregarLinks);
		return ResponseEntity.ok(citas);
	}

	@GetMapping("/jpql/fecha")
	public ResponseEntity<List<CitaMedicaResponseDTO>> buscarPorFechaJPQL(@RequestParam LocalDate fecha) {

		List<CitaMedicaResponseDTO> citas = citaService.buscarPorFechaJPQL(fecha);
		citas.forEach(this::agregarLinks);
		return ResponseEntity.ok(citas);
	}

	@GetMapping("/nativo/activas")
	public ResponseEntity<List<CitaMedicaResponseDTO>> obtenerActivasNativo() {

		List<CitaMedicaResponseDTO> citas = citaService.obtenerCitasActivasNativo();
		citas.forEach(this::agregarLinks);
		return ResponseEntity.ok(citas);
	}

	@GetMapping("/nativo/medico")
	public ResponseEntity<List<CitaMedicaResponseDTO>> buscarPorMedicoNativo(@RequestParam String medico) {

		List<CitaMedicaResponseDTO> citas = citaService.buscarPorMedicoNativo(medico);
		citas.forEach(this::agregarLinks);
		return ResponseEntity.ok(citas);
	}

	@GetMapping("/nativo/fecha")
	public ResponseEntity<List<CitaMedicaResponseDTO>> buscarPorFechaNativo(@RequestParam LocalDate fecha) {

		List<CitaMedicaResponseDTO> citas = citaService.buscarPorFechaNativo(fecha);
		citas.forEach(this::agregarLinks);
		return ResponseEntity.ok(citas);
	}

	@PostMapping
	public ResponseEntity<CitaMedicaResponseDTO> programarCita(@Valid @RequestBody CitaMedicaRequestDTO citaRequest) {

		CitaMedicaResponseDTO citaCreada = citaService.programarCita(citaRequest);
		agregarLinks(citaCreada);
		return ResponseEntity.status(HttpStatus.CREATED).body(citaCreada);
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> actualizarCita(@PathVariable Long id,
			@Valid @RequestBody CitaMedicaRequestDTO citaRequest) {

		CitaMedicaResponseDTO citaActualizada = citaService.actualizarCita(id, citaRequest);

		if (citaActualizada == null) {

			return ResponseEntity.notFound().build();
		}

		agregarLinks(citaActualizada);
		return ResponseEntity.ok(citaActualizada);
	}

	@PatchMapping("/{id}/cancelar")
	public ResponseEntity<String> cancelarCita(@PathVariable Long id) {

		boolean cancelada = citaService.cancelarCita(id);

		if (cancelada) {

			return ResponseEntity.ok("Cita cancelada exitosamente.");
		}

		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cita no encontrada.");
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> eliminarCita(@PathVariable Long id) {

		boolean eliminada = citaService.eliminarCita(id);

		if (!eliminada) {

			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.noContent().build();
	}

	@PutMapping("/{id}/desactivar")
	public ResponseEntity<?> desactivarCita(@PathVariable Long id) {

		boolean desactivada = citaService.desactivarCita(id);

		if (!desactivada) {

			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.noContent().build();
	}

	private void agregarLinks(CitaMedicaResponseDTO cita) {
		cita.add(linkTo(methodOn(CitaController.class).obtenerPorId(cita.getId())).withSelfRel());
		cita.add(linkTo(methodOn(CitaController.class).obtenerTodas()).withRel("citas"));
		cita.add(linkTo(methodOn(CitaController.class).actualizarCita(cita.getId(), null)).withRel("actualizar"));
		cita.add(linkTo(methodOn(CitaController.class).eliminarCita(cita.getId())).withRel("eliminar"));
		cita.add(linkTo(methodOn(CitaController.class).desactivarCita(cita.getId())).withRel("desactivar"));
	}
}
