package s3.mascotas.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import s3.mascotas.dto.OrdenCompraRequestDTO;
import s3.mascotas.dto.OrdenCompraResponseDTO;
import s3.mascotas.service.OrdenService;

@WebMvcTest(OrdenController.class)
@DisplayName("Pruebas Unitarias - OrdenController")
class OrdenControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OrdenService ordenService;

	@Autowired
	private ObjectMapper objectMapper;

	private OrdenCompraResponseDTO ordenResponseDTO;
	private OrdenCompraRequestDTO ordenRequestDTO;

	@BeforeEach
	void setUp() {
		ordenResponseDTO = new OrdenCompraResponseDTO();
		ordenResponseDTO.setId(1L);
		ordenResponseDTO.setProducto("Alimento Premium para Perro");
		ordenResponseDTO.setCategoria("Perro");
		ordenResponseDTO.setCantidad(3);
		ordenResponseDTO.setPrecioUnitario(15000);
		ordenResponseDTO.setTotal(45000);
		ordenResponseDTO.setEstado("CREADA");

		ordenRequestDTO = new OrdenCompraRequestDTO();
		ordenRequestDTO.setProducto("Alimento Premium para Perro");
		ordenRequestDTO.setCategoria("Perro");
		ordenRequestDTO.setCantidad(3);
		ordenRequestDTO.setPrecioUnitario(15000);
	}

	@Test
	@DisplayName("GET /ordenes - Debería obtener todas las órdenes de compra")
	void deberiaObtenerTodasLasOrdenes() throws Exception {
		// Arrange
		OrdenCompraResponseDTO orden2 = new OrdenCompraResponseDTO();
		orden2.setId(2L);
		orden2.setProducto("Arena Sanitaria para Gato");
		orden2.setCategoria("Gato");
		orden2.setCantidad(null);
		orden2.setPrecioUnitario(8000);
		orden2.setTotal(16000);
		orden2.setEstado("CREADA");

		List<OrdenCompraResponseDTO> ordenes = Arrays.asList(ordenResponseDTO, orden2);
		when(ordenService.obtenerTodas()).thenReturn(ordenes);

		// Act & Assert
		mockMvc.perform(get("/ordenes").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].id", is(1)))
				.andExpect(jsonPath("$[0].producto", is("Alimento Premium para Perro")))
				.andExpect(jsonPath("$[0].categoria", is("Perro")))
				.andExpect(jsonPath("$[0].total", is(45000)))
				.andExpect(jsonPath("$[0].estado", is("CREADA")))
				.andExpect(jsonPath("$[1].id", is(2)))
				.andExpect(jsonPath("$[1].producto", is("Arena Sanitaria para Gato")));

		verify(ordenService, times(1)).obtenerTodas();
	}

	@Test
	@DisplayName("POST /ordenes - Debería crear una nueva orden de compra")
	void deberiaCrearNuevaOrden() throws Exception {
		// Arrange
		when(ordenService.crearOrden(any(OrdenCompraRequestDTO.class))).thenReturn(ordenResponseDTO);

		// Act & Assert
		mockMvc.perform(post("/ordenes")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(ordenRequestDTO)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id", is(1)))
				.andExpect(jsonPath("$.producto", is("Alimento Premium para Perro")))
				.andExpect(jsonPath("$.categoria", is("Perro")))
				.andExpect(jsonPath("$.cantidad", is(3)))
				.andExpect(jsonPath("$.precioUnitario", is(15000)))
				.andExpect(jsonPath("$.total", is(45000)))
				.andExpect(jsonPath("$.estado", is("CREADA")));

		verify(ordenService, times(1)).crearOrden(any(OrdenCompraRequestDTO.class));
	}
}
