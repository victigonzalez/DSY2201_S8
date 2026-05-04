package s3.reservas.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import s3.reservas.controller.CitaController;
import s3.reservas.dto.CitaMedicaRequestDTO;
import s3.reservas.entity.CitaMedicaEntity;
import s3.reservas.repository.CitaMedicaRepository;
import s3.reservas.service.CitaService;

@WebMvcTest(CitaController.class)
@Import(CitaService.class)
@DisplayName("Pruebas de Integración - Controller (real) -> Service (real) -> Repository (mock)")
class CitaIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	// Solo el repositorio es mock, controller y service son instancias reales
	@MockitoBean
	private CitaMedicaRepository citaMedicaRepository;

	private ObjectMapper objectMapper;

	private CitaMedicaEntity entityCita1;
	private CitaMedicaEntity entityCita2;

	@BeforeEach
	void setUp() {
		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());

		entityCita1 = new CitaMedicaEntity();
		entityCita1.setId(1L);
		entityCita1.setPaciente("Juan Pérez");
		entityCita1.setMedico("Dra. María González");
		entityCita1.setFecha(LocalDate.of(2026, 6, 15));
		entityCita1.setHora(LocalTime.of(10, 0));
		entityCita1.setEstado("PROGRAMADA");
		entityCita1.setFechaCreacion(LocalDateTime.now());
		entityCita1.setActivo(1);

		entityCita2 = new CitaMedicaEntity();
		entityCita2.setId(2L);
		entityCita2.setPaciente("Ana López");
		entityCita2.setMedico("Dr. Carlos Ruiz");
		entityCita2.setFecha(LocalDate.of(2026, 6, 16));
		entityCita2.setHora(LocalTime.of(14, 0));
		entityCita2.setEstado("PROGRAMADA");
		entityCita2.setFechaCreacion(LocalDateTime.now());
		entityCita2.setActivo(1);
	}

	// -------------------------------------------------------------------------
	// GET /citas
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("GET /citas - Debería retornar 200 con la lista completa de citas")
	void deberiaRetornarListaCompleta() throws Exception {
		// Arrange
		when(citaMedicaRepository.findAll()).thenReturn(Arrays.asList(entityCita1, entityCita2));

		// Act & Assert
		mockMvc.perform(get("/citas").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].id", is(1)))
				.andExpect(jsonPath("$[0].paciente", is("Juan Pérez")))
				.andExpect(jsonPath("$[0].medico", is("Dra. María González")))
				.andExpect(jsonPath("$[0].estado", is("PROGRAMADA")))
				.andExpect(jsonPath("$[1].id", is(2)))
				.andExpect(jsonPath("$[1].paciente", is("Ana López")));

		verify(citaMedicaRepository, times(1)).findAll();
	}

	@Test
	@DisplayName("GET /citas - Debería retornar 200 con lista vacía cuando no existen citas")
	void deberiaRetornarListaVacia() throws Exception {
		// Arrange
		when(citaMedicaRepository.findAll()).thenReturn(Collections.emptyList());

		// Act & Assert
		mockMvc.perform(get("/citas").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		verify(citaMedicaRepository, times(1)).findAll();
	}

	// -------------------------------------------------------------------------
	// GET /citas/{id}
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("GET /citas/{id} - Debería retornar 200 con los datos de la cita cuando existe")
	void deberiaRetornarCitaCuandoExiste() throws Exception {
		// Arrange
		when(citaMedicaRepository.findById(1L)).thenReturn(Optional.of(entityCita1));

		// Act & Assert
		mockMvc.perform(get("/citas/{id}", 1L).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(1)))
				.andExpect(jsonPath("$.paciente", is("Juan Pérez")))
				.andExpect(jsonPath("$.medico", is("Dra. María González")))
				.andExpect(jsonPath("$.estado", is("PROGRAMADA")));

		verify(citaMedicaRepository, times(1)).findById(1L);
	}

	@Test
	@DisplayName("GET /citas/{id} - Debería retornar 404 cuando la cita no existe")
	void deberiaRetornar404CuandoNoExiste() throws Exception {
		// Arrange
		when(citaMedicaRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		mockMvc.perform(get("/citas/{id}", 99L).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isNotFound());

		verify(citaMedicaRepository, times(1)).findById(99L);
	}

	// -------------------------------------------------------------------------
	// GET /citas/buscar-parcial
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("GET /citas/buscar-parcial - Debería retornar citas cuyo médico contiene el parámetro dado")
	void deberiaRetornarCitasCoincidentes() throws Exception {
		// Arrange
		when(citaMedicaRepository.findByMedicoContaining("González")).thenReturn(List.of(entityCita1));

		// Act & Assert
		mockMvc.perform(get("/citas/buscar-parcial").param("medico", "González")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].medico", is("Dra. María González")));

		verify(citaMedicaRepository, times(1)).findByMedicoContaining("González");
	}

	// -------------------------------------------------------------------------
	// GET /citas/jpql/activas
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("GET /citas/jpql/activas - Debería retornar sólo las citas activas vía JPQL")
	void deberiaRetornarCitasActivas() throws Exception {
		// Arrange
		when(citaMedicaRepository.obtenerCitasActivasJPQL()).thenReturn(Arrays.asList(entityCita1, entityCita2));

		// Act & Assert
		mockMvc.perform(get("/citas/jpql/activas").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].id", is(1)))
				.andExpect(jsonPath("$[1].id", is(2)));

		verify(citaMedicaRepository, times(1)).obtenerCitasActivasJPQL();
	}

	// -------------------------------------------------------------------------
	// POST /citas
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("POST /citas - Debería crear la cita y retornar 201 con los datos persistidos")
	void deberiaCrearCitaExitosamente() throws Exception {
		// Arrange
		CitaMedicaRequestDTO request = new CitaMedicaRequestDTO(
				"Carlos Muñoz", "Dra. María González",
				LocalDate.of(2026, 7, 10), LocalTime.of(11, 0));

		CitaMedicaEntity guardado = new CitaMedicaEntity();
		guardado.setId(3L);
		guardado.setPaciente("Carlos Muñoz");
		guardado.setMedico("Dra. María González");
		guardado.setFecha(LocalDate.of(2026, 7, 10));
		guardado.setHora(LocalTime.of(11, 0));
		guardado.setEstado("PROGRAMADA");
		guardado.setFechaCreacion(LocalDateTime.now());
		guardado.setActivo(1);

		when(citaMedicaRepository.findByMedicoAndFechaAndHoraAndEstado(
				"Dra. María González", LocalDate.of(2026, 7, 10),
				LocalTime.of(11, 0), "PROGRAMADA"))
				.thenReturn(Collections.emptyList());
		when(citaMedicaRepository.save(any(CitaMedicaEntity.class))).thenReturn(guardado);

		// Act & Assert
		mockMvc.perform(post("/citas").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id", is(3)))
				.andExpect(jsonPath("$.paciente", is("Carlos Muñoz")))
				.andExpect(jsonPath("$.medico", is("Dra. María González")))
				.andExpect(jsonPath("$.estado", is("PROGRAMADA")));

		verify(citaMedicaRepository, times(1)).save(any(CitaMedicaEntity.class));
	}

	@Test
	@DisplayName("POST /citas - Debería retornar 400 cuando el paciente está vacío")
	void deberiaRetornar400ConPacienteVacio() throws Exception {
		// Arrange — paciente en blanco viola @NotBlank
		CitaMedicaRequestDTO requestInvalido = new CitaMedicaRequestDTO(
				"", "Dra. María González",
				LocalDate.of(2026, 7, 10), LocalTime.of(11, 0));

		// Act & Assert
		mockMvc.perform(post("/citas").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(requestInvalido)))
				.andExpect(status().isBadRequest());

		verify(citaMedicaRepository, never()).save(any());
	}

	// -------------------------------------------------------------------------
	// PUT /citas/{id}
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("PUT /citas/{id} - Debería actualizar la cita y retornar 200 cuando existe")
	void deberiaActualizarCitaCuandoExiste() throws Exception {
		// Arrange
		CitaMedicaRequestDTO request = new CitaMedicaRequestDTO(
				"Juan Pérez Actualizado", "Dr. Carlos Ruiz",
				LocalDate.of(2026, 8, 1), LocalTime.of(15, 0));

		CitaMedicaEntity actualizado = new CitaMedicaEntity();
		actualizado.setId(1L);
		actualizado.setPaciente("Juan Pérez Actualizado");
		actualizado.setMedico("Dr. Carlos Ruiz");
		actualizado.setFecha(LocalDate.of(2026, 8, 1));
		actualizado.setHora(LocalTime.of(15, 0));
		actualizado.setEstado("PROGRAMADA");
		actualizado.setFechaCreacion(entityCita1.getFechaCreacion());
		actualizado.setActivo(1);

		when(citaMedicaRepository.findById(1L)).thenReturn(Optional.of(entityCita1));
		when(citaMedicaRepository.save(any(CitaMedicaEntity.class))).thenReturn(actualizado);

		// Act & Assert
		mockMvc.perform(put("/citas/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(1)))
				.andExpect(jsonPath("$.paciente", is("Juan Pérez Actualizado")))
				.andExpect(jsonPath("$.medico", is("Dr. Carlos Ruiz")));

		verify(citaMedicaRepository, times(1)).findById(1L);
		verify(citaMedicaRepository, times(1)).save(any(CitaMedicaEntity.class));
	}

	@Test
	@DisplayName("PUT /citas/{id} - Debería retornar 404 cuando la cita a actualizar no existe")
	void deberiaRetornar404CuandoNoExisteParaActualizar() throws Exception {
		// Arrange
		CitaMedicaRequestDTO request = new CitaMedicaRequestDTO(
				"Fantasma", "Dr. Fantasma",
				LocalDate.of(2026, 8, 1), LocalTime.of(10, 0));
		when(citaMedicaRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		mockMvc.perform(put("/citas/{id}", 99L).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isNotFound());

		verify(citaMedicaRepository, times(1)).findById(99L);
		verify(citaMedicaRepository, never()).save(any());
	}

	// -------------------------------------------------------------------------
	// DELETE /citas/{id}
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("DELETE /citas/{id} - Debería eliminar la cita y retornar 204 cuando existe")
	void deberiaEliminarCitaCuandoExiste() throws Exception {
		// Arrange
		when(citaMedicaRepository.existsById(1L)).thenReturn(true);

		// Act & Assert
		mockMvc.perform(delete("/citas/{id}", 1L))
				.andExpect(status().isNoContent());

		verify(citaMedicaRepository, times(1)).existsById(1L);
		verify(citaMedicaRepository, times(1)).deleteById(1L);
	}

	@Test
	@DisplayName("DELETE /citas/{id} - Debería retornar 404 cuando la cita a eliminar no existe")
	void deberiaRetornar404CuandoNoExisteParaEliminar() throws Exception {
		// Arrange
		when(citaMedicaRepository.existsById(99L)).thenReturn(false);

		// Act & Assert
		mockMvc.perform(delete("/citas/{id}", 99L))
				.andExpect(status().isNotFound());

		verify(citaMedicaRepository, times(1)).existsById(99L);
		verify(citaMedicaRepository, never()).deleteById(anyLong());
	}

	// -------------------------------------------------------------------------
	// PUT /citas/{id}/desactivar
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("PUT /citas/{id}/desactivar - Debería desactivar la cita (activo=0) y retornar 204 cuando existe")
	void deberiaDesactivarCitaCuandoExiste() throws Exception {
		// Arrange
		when(citaMedicaRepository.findById(1L)).thenReturn(Optional.of(entityCita1));
		when(citaMedicaRepository.save(any(CitaMedicaEntity.class))).thenReturn(entityCita1);

		// Act & Assert
		mockMvc.perform(put("/citas/{id}/desactivar", 1L))
				.andExpect(status().isNoContent());

		verify(citaMedicaRepository, times(1)).findById(1L);
		verify(citaMedicaRepository, times(1)).save(any(CitaMedicaEntity.class));
	}

	@Test
	@DisplayName("PUT /citas/{id}/desactivar - Debería retornar 404 cuando la cita a desactivar no existe")
	void deberiaRetornar404CuandoNoExisteParaDesactivar() throws Exception {
		// Arrange
		when(citaMedicaRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		mockMvc.perform(put("/citas/{id}/desactivar", 99L))
				.andExpect(status().isNotFound());

		verify(citaMedicaRepository, times(1)).findById(99L);
		verify(citaMedicaRepository, never()).save(any());
	}
}
