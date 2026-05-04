package s3.reservas.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import s3.reservas.dto.CitaMedicaRequestDTO;
import s3.reservas.dto.CitaMedicaResponseDTO;
import s3.reservas.service.CitaService;

@WebMvcTest(CitaController.class)
@DisplayName("Pruebas Unitarias - CitaController")
class CitaControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CitaService citaService;

	private ObjectMapper objectMapper;
	private CitaMedicaResponseDTO citaResponseDTO;
	private CitaMedicaRequestDTO citaRequestDTO;

	@BeforeEach
	void setUp() {
		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());

		citaResponseDTO = new CitaMedicaResponseDTO();
		citaResponseDTO.setId(1L);
		citaResponseDTO.setPaciente("Juan Pérez");
		citaResponseDTO.setMedico("Dra. María González");
		citaResponseDTO.setFecha(LocalDate.of(2026, 6, 15));
		citaResponseDTO.setHora(LocalTime.of(10, 0));
		citaResponseDTO.setEstado("PROGRAMADA");

		citaRequestDTO = new CitaMedicaRequestDTO();
		citaRequestDTO.setPaciente("Juan Pérez");
		citaRequestDTO.setMedico("Dra. María González");
		citaRequestDTO.setFecha(LocalDate.of(2026, 6, 15));
		citaRequestDTO.setHora(LocalTime.of(10, 0));
	}

	@Test
	@DisplayName("GET /citas - Debería obtener todas las citas médicas")
	void deberiaObtenerTodasLasCitas() throws Exception {
		// Arrange
		CitaMedicaResponseDTO cita2 = new CitaMedicaResponseDTO();
		cita2.setId(2L);
		cita2.setPaciente("Ana López");
		cita2.setMedico("Dr. Carlos Ruiz");
		cita2.setFecha(LocalDate.of(2026, 6, 16));
		cita2.setHora(LocalTime.of(14, 0));
		cita2.setEstado("PROGRAMADA");

		List<CitaMedicaResponseDTO> citas = Arrays.asList(citaResponseDTO, cita2);
		when(citaService.obtenerTodas()).thenReturn(citas);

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

		verify(citaService, times(1)).obtenerTodas();
	}

	@Test
	@DisplayName("POST /citas - Debería programar una nueva cita médica")
	void deberiaProgramarNuevaCita() throws Exception {
		// Arrange
		when(citaService.programarCita(any(CitaMedicaRequestDTO.class))).thenReturn(citaResponseDTO);

		// Act & Assert
		mockMvc.perform(post("/citas")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(citaRequestDTO)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id", is(1)))
				.andExpect(jsonPath("$.paciente", is("Juan Pérez")))
				.andExpect(jsonPath("$.medico", is("Dra. María González")))
				.andExpect(jsonPath("$.estado", is("PROGRAMADA")));

		verify(citaService, times(1)).programarCita(any(CitaMedicaRequestDTO.class));
	}
}
