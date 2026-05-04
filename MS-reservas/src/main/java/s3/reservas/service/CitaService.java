package s3.reservas.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import s3.reservas.dto.CitaMedicaRequestDTO;
import s3.reservas.dto.CitaMedicaResponseDTO;
import s3.reservas.entity.CitaMedicaEntity;
import s3.reservas.repository.CitaMedicaRepository;

@Service
public class CitaService {

	private final CitaMedicaRepository citaMedicaRepository;

	public CitaService(CitaMedicaRepository citaMedicaRepository) {

		this.citaMedicaRepository = citaMedicaRepository;
	}

	public List<CitaMedicaResponseDTO> obtenerTodas() {

		return citaMedicaRepository.findAll().stream().map(this::toDTO).toList();
	}

	public CitaMedicaResponseDTO obtenerPorId(Long id) {

		Optional<CitaMedicaEntity> cita = citaMedicaRepository.findById(id);
		return cita.map(this::toDTO).orElse(null);
	}

	public List<CitaMedicaResponseDTO> buscarPorMedicoParcial(String medico) {

		return citaMedicaRepository.findByMedicoContaining(medico).stream().map(this::toDTO).toList();
	}

	public List<CitaMedicaResponseDTO> obtenerCitasActivasJPQL() {

		return citaMedicaRepository.obtenerCitasActivasJPQL().stream().map(this::toDTO).toList();
	}

	public List<CitaMedicaResponseDTO> buscarPorMedicoJPQL(String medico) {

		return citaMedicaRepository.buscarPorMedicoJPQL(medico).stream().map(this::toDTO).toList();
	}

	public List<CitaMedicaResponseDTO> buscarPorFechaJPQL(LocalDate fecha) {

		return citaMedicaRepository.buscarPorFechaJPQL(fecha).stream().map(this::toDTO).toList();
	}

	public List<CitaMedicaResponseDTO> obtenerCitasActivasNativo() {

		return citaMedicaRepository.obtenerCitasActivasNativo().stream().map(this::toDTO).toList();
	}

	public List<CitaMedicaResponseDTO> buscarPorMedicoNativo(String medico) {

		return citaMedicaRepository.buscarPorMedicoNativo(medico).stream().map(this::toDTO).toList();
	}

	public List<CitaMedicaResponseDTO> buscarPorFechaNativo(LocalDate fecha) {

		return citaMedicaRepository.buscarPorFechaNativo(fecha).stream().map(this::toDTO).toList();
	}

	public CitaMedicaResponseDTO programarCita(CitaMedicaRequestDTO citaRequest) {

		// Validación de integridad: Verificar si el médico ya tiene una cita a esa hora y fecha
		List<CitaMedicaEntity> conflictos = citaMedicaRepository
				.findByMedicoAndFechaAndHoraAndEstado(citaRequest.getMedico(), citaRequest.getFecha(),
						citaRequest.getHora(), "PROGRAMADA");

		if (!conflictos.isEmpty()) {

			throw new IllegalArgumentException("El médico ya tiene una cita programada en ese horario.");
		}

		CitaMedicaEntity cita = new CitaMedicaEntity();
		cita.setPaciente(citaRequest.getPaciente());
		cita.setMedico(citaRequest.getMedico());
		cita.setFecha(citaRequest.getFecha());
		cita.setHora(citaRequest.getHora());
		cita.setEstado("PROGRAMADA");
		cita.setFechaCreacion(LocalDateTime.now());
		cita.setActivo(1);

		CitaMedicaEntity citaGuardada = citaMedicaRepository.save(cita);
		return toDTO(citaGuardada);
	}

	public CitaMedicaResponseDTO actualizarCita(Long id, CitaMedicaRequestDTO citaRequest) {

		Optional<CitaMedicaEntity> citaOptional = citaMedicaRepository.findById(id);

		if (citaOptional.isEmpty()) {

			return null;
		}

		CitaMedicaEntity cita = citaOptional.get();
		cita.setPaciente(citaRequest.getPaciente());
		cita.setMedico(citaRequest.getMedico());
		cita.setFecha(citaRequest.getFecha());
		cita.setHora(citaRequest.getHora());

		CitaMedicaEntity citaActualizada = citaMedicaRepository.save(cita);
		return toDTO(citaActualizada);
	}

	public boolean cancelarCita(Long id) {

		Optional<CitaMedicaEntity> citaOptional = citaMedicaRepository.findById(id);

		if (citaOptional.isEmpty()) {

			return false;
		}

		CitaMedicaEntity cita = citaOptional.get();
		cita.setEstado("CANCELADA");
		citaMedicaRepository.save(cita);

		return true;
	}

	public boolean eliminarCita(Long id) {

		if (citaMedicaRepository.existsById(id)) {
			citaMedicaRepository.deleteById(id);
			return true;
		}

		return false;
	}

	public boolean desactivarCita(Long id) {

		Optional<CitaMedicaEntity> citaOptional = citaMedicaRepository.findById(id);

		if (citaOptional.isEmpty()) {

			return false;
		}

		CitaMedicaEntity cita = citaOptional.get();
		cita.setActivo(0);
		citaMedicaRepository.save(cita);

		return true;
	}

	public List<LocalTime> consultarDisponibilidad(String medico, LocalDate fecha) {

		if (fecha.isBefore(LocalDate.now())) {

			throw new IllegalArgumentException("No se puede consultar disponibilidad para fechas pasadas.");
		}

		// Horario de atención estándar: 09:00 a 17:00
		List<LocalTime> horarioLaboral = List.of(
				LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0), LocalTime.of(12, 0),
				LocalTime.of(14, 0), LocalTime.of(15, 0), LocalTime.of(16, 0), LocalTime.of(17, 0));

		List<LocalTime> horasOcupadas = citaMedicaRepository.obtenerCitasActivasJPQL().stream()
				.filter(c -> c.getMedico().equalsIgnoreCase(medico) &&
						c.getFecha().equals(fecha) &&
						c.getEstado().equals("PROGRAMADA"))
				.map(CitaMedicaEntity::getHora)
				.toList();

		return horarioLaboral.stream()
				.filter(hora -> !horasOcupadas.contains(hora))
				.collect(Collectors.toList());
	}

	private CitaMedicaResponseDTO toDTO(CitaMedicaEntity cita) {

		return new CitaMedicaResponseDTO(cita.getId(), cita.getPaciente(), cita.getMedico(),
				cita.getFecha(), cita.getHora(), cita.getEstado());
	}
}
