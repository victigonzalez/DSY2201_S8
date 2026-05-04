package s3.mascotas.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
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

import java.time.LocalDateTime;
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

import s3.mascotas.controller.OrdenController;
import s3.mascotas.dto.OrdenCompraRequestDTO;
import s3.mascotas.entity.OrdenCompraEntity;
import s3.mascotas.repository.OrdenCompraRepository;
import s3.mascotas.service.OrdenService;

@WebMvcTest(OrdenController.class)
@Import(OrdenService.class)
@DisplayName("Pruebas de Integración - Controller (real) -> Service (real) -> Repository (mock)")
class OrdenIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	// Solo el repositorio es mock, controller y service son instancias reales
	@MockitoBean
	private OrdenCompraRepository ordenCompraRepository;

	@Autowired
	private ObjectMapper objectMapper;

	private OrdenCompraEntity entityAlimento;
	private OrdenCompraEntity entityArena;

	@BeforeEach
	void setUp() {
		entityAlimento = new OrdenCompraEntity();
		entityAlimento.setId(1L);
		entityAlimento.setProducto("Alimento Premium para Perro");
		entityAlimento.setCategoria("Perro");
		entityAlimento.setCantidad(3);
		entityAlimento.setPrecioUnitario(15000);
		entityAlimento.setTotal(45000);
		entityAlimento.setEstado("CREADA");
		entityAlimento.setFechaCreacion(LocalDateTime.now());
		entityAlimento.setActivo(1);

		entityArena = new OrdenCompraEntity();
		entityArena.setId(2L);
		entityArena.setProducto("Arena Sanitaria para Gato");
		entityArena.setCategoria("Gato");
		entityArena.setCantidad(2);
		entityArena.setPrecioUnitario(8000);
		entityArena.setTotal(16000);
		entityArena.setEstado("CREADA");
		entityArena.setFechaCreacion(LocalDateTime.now());
		entityArena.setActivo(1);
	}

	// -------------------------------------------------------------------------
	// GET /ordenes
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("GET /ordenes - Debería retornar 200 con la lista completa de órdenes")
	void deberiaRetornarListaCompleta() throws Exception {
		// Arrange
		when(ordenCompraRepository.findAll()).thenReturn(Arrays.asList(entityAlimento, entityArena));

		// Act & Assert
		mockMvc.perform(get("/ordenes").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].id", is(1)))
				.andExpect(jsonPath("$[0].producto", is("Alimento Premium para Perro")))
				.andExpect(jsonPath("$[0].categoria", is("Perro")))
				.andExpect(jsonPath("$[0].total", is(45000)))
				.andExpect(jsonPath("$[1].id", is(2)))
				.andExpect(jsonPath("$[1].producto", is("Arena Sanitaria para Gato")));

		verify(ordenCompraRepository, times(1)).findAll();
	}

	@Test
	@DisplayName("GET /ordenes - Debería retornar 200 con lista vacía cuando no existen órdenes")
	void deberiaRetornarListaVacia() throws Exception {
		// Arrange
		when(ordenCompraRepository.findAll()).thenReturn(Collections.emptyList());

		// Act & Assert
		mockMvc.perform(get("/ordenes").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		verify(ordenCompraRepository, times(1)).findAll();
	}

	// -------------------------------------------------------------------------
	// GET /ordenes/{id}
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("GET /ordenes/{id} - Debería retornar 200 con los datos de la orden cuando existe")
	void deberiaRetornarOrdenCuandoExiste() throws Exception {
		// Arrange
		when(ordenCompraRepository.findById(1L)).thenReturn(Optional.of(entityAlimento));

		// Act & Assert
		mockMvc.perform(get("/ordenes/{id}", 1L).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(1)))
				.andExpect(jsonPath("$.producto", is("Alimento Premium para Perro")))
				.andExpect(jsonPath("$.categoria", is("Perro")))
				.andExpect(jsonPath("$.total", is(45000)));

		verify(ordenCompraRepository, times(1)).findById(1L);
	}

	@Test
	@DisplayName("GET /ordenes/{id} - Debería retornar 404 cuando la orden no existe")
	void deberiaRetornar404CuandoNoExiste() throws Exception {
		// Arrange
		when(ordenCompraRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		mockMvc.perform(get("/ordenes/{id}", 99L).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isNotFound());

		verify(ordenCompraRepository, times(1)).findById(99L);
	}

	// -------------------------------------------------------------------------
	// GET /ordenes/buscar-parcial
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("GET /ordenes/buscar-parcial - Debería retornar órdenes cuyo producto contiene el parámetro dado")
	void deberiaRetornarOrdenesCoincidentes() throws Exception {
		// Arrange
		when(ordenCompraRepository.findByProductoContaining("Alimento")).thenReturn(List.of(entityAlimento));

		// Act & Assert
		mockMvc.perform(get("/ordenes/buscar-parcial").param("producto", "Alimento")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].producto", is("Alimento Premium para Perro")));

		verify(ordenCompraRepository, times(1)).findByProductoContaining("Alimento");
	}

	// -------------------------------------------------------------------------
	// GET /ordenes/jpql/activas
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("GET /ordenes/jpql/activas - Debería retornar sólo las órdenes activas vía JPQL")
	void deberiaRetornarOrdenesActivas() throws Exception {
		// Arrange
		when(ordenCompraRepository.obtenerOrdenesActivasJPQL()).thenReturn(Arrays.asList(entityAlimento, entityArena));

		// Act & Assert
		mockMvc.perform(get("/ordenes/jpql/activas").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].id", is(1)))
				.andExpect(jsonPath("$[1].id", is(2)));

		verify(ordenCompraRepository, times(1)).obtenerOrdenesActivasJPQL();
	}

	// -------------------------------------------------------------------------
	// POST /ordenes
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("POST /ordenes - Debería crear la orden y retornar 201 con los datos persistidos")
	void deberiaCrearOrdenExitosamente() throws Exception {
		// Arrange
		OrdenCompraRequestDTO request = new OrdenCompraRequestDTO("Juguete para Gato", "Gato", 5, 3000);

		OrdenCompraEntity guardado = new OrdenCompraEntity();
		guardado.setId(3L);
		guardado.setProducto("Juguete para Gato");
		guardado.setCategoria("Gato");
		guardado.setCantidad(5);
		guardado.setPrecioUnitario(3000);
		guardado.setTotal(15000);
		guardado.setEstado("CREADA");
		guardado.setFechaCreacion(LocalDateTime.now());
		guardado.setActivo(1);

		when(ordenCompraRepository.save(any(OrdenCompraEntity.class))).thenReturn(guardado);

		// Act & Assert
		mockMvc.perform(post("/ordenes").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id", is(3)))
				.andExpect(jsonPath("$.producto", is("Juguete para Gato")))
				.andExpect(jsonPath("$.categoria", is("Gato")))
				.andExpect(jsonPath("$.total", is(15000)))
				.andExpect(jsonPath("$.estado", is("CREADA")));

		verify(ordenCompraRepository, times(1)).save(any(OrdenCompraEntity.class));
	}

	@Test
	@DisplayName("POST /ordenes - Debería retornar 400 cuando el producto está vacío")
	void deberiaRetornar400ConProductoVacio() throws Exception {
		// Arrange — producto en blanco viola @NotBlank
		OrdenCompraRequestDTO requestInvalido = new OrdenCompraRequestDTO("", "Perro", 2, 5000);

		// Act & Assert
		mockMvc.perform(post("/ordenes").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(requestInvalido)))
				.andExpect(status().isBadRequest());

		verify(ordenCompraRepository, never()).save(any());
	}

	// -------------------------------------------------------------------------
	// PUT /ordenes/{id}
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("PUT /ordenes/{id} - Debería actualizar la orden y retornar 200 cuando existe")
	void deberiaActualizarOrdenCuandoExiste() throws Exception {
		// Arrange
		OrdenCompraRequestDTO request = new OrdenCompraRequestDTO("Alimento Actualizado", "Perro", 5, 20000);

		OrdenCompraEntity actualizado = new OrdenCompraEntity();
		actualizado.setId(1L);
		actualizado.setProducto("Alimento Actualizado");
		actualizado.setCategoria("Perro");
		actualizado.setCantidad(5);
		actualizado.setPrecioUnitario(20000);
		actualizado.setTotal(100000);
		actualizado.setEstado("CREADA");
		actualizado.setFechaCreacion(entityAlimento.getFechaCreacion());
		actualizado.setActivo(1);

		when(ordenCompraRepository.findById(1L)).thenReturn(Optional.of(entityAlimento));
		when(ordenCompraRepository.save(any(OrdenCompraEntity.class))).thenReturn(actualizado);

		// Act & Assert
		mockMvc.perform(put("/ordenes/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(1)))
				.andExpect(jsonPath("$.producto", is("Alimento Actualizado")))
				.andExpect(jsonPath("$.total", is(100000)));

		verify(ordenCompraRepository, times(1)).findById(1L);
		verify(ordenCompraRepository, times(1)).save(any(OrdenCompraEntity.class));
	}

	@Test
	@DisplayName("PUT /ordenes/{id} - Debería retornar 404 cuando la orden a actualizar no existe")
	void deberiaRetornar404CuandoNoExisteParaActualizar() throws Exception {
		// Arrange
		OrdenCompraRequestDTO request = new OrdenCompraRequestDTO("Producto Fantasma", "Perro", 1, 1000);
		when(ordenCompraRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		mockMvc.perform(put("/ordenes/{id}", 99L).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isNotFound());

		verify(ordenCompraRepository, times(1)).findById(99L);
		verify(ordenCompraRepository, never()).save(any());
	}

	// -------------------------------------------------------------------------
	// DELETE /ordenes/{id}
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("DELETE /ordenes/{id} - Debería eliminar la orden y retornar 204 cuando existe")
	void deberiaEliminarOrdenCuandoExiste() throws Exception {
		// Arrange
		when(ordenCompraRepository.existsById(1L)).thenReturn(true);

		// Act & Assert
		mockMvc.perform(delete("/ordenes/{id}", 1L))
				.andExpect(status().isNoContent());

		verify(ordenCompraRepository, times(1)).existsById(1L);
		verify(ordenCompraRepository, times(1)).deleteById(1L);
	}

	@Test
	@DisplayName("DELETE /ordenes/{id} - Debería retornar 404 cuando la orden a eliminar no existe")
	void deberiaRetornar404CuandoNoExisteParaEliminar() throws Exception {
		// Arrange
		when(ordenCompraRepository.existsById(99L)).thenReturn(false);

		// Act & Assert
		mockMvc.perform(delete("/ordenes/{id}", 99L))
				.andExpect(status().isNotFound());

		verify(ordenCompraRepository, times(1)).existsById(99L);
		verify(ordenCompraRepository, never()).deleteById(anyLong());
	}

	// -------------------------------------------------------------------------
	// PUT /ordenes/{id}/desactivar
	// -------------------------------------------------------------------------

	@Test
	@DisplayName("PUT /ordenes/{id}/desactivar - Debería desactivar la orden (activo=0) y retornar 204 cuando existe")
	void deberiaDesactivarOrdenCuandoExiste() throws Exception {
		// Arrange
		when(ordenCompraRepository.findById(1L)).thenReturn(Optional.of(entityAlimento));
		when(ordenCompraRepository.save(any(OrdenCompraEntity.class))).thenReturn(entityAlimento);

		// Act & Assert
		mockMvc.perform(put("/ordenes/{id}/desactivar", 1L))
				.andExpect(status().isNoContent());

		verify(ordenCompraRepository, times(1)).findById(1L);
		verify(ordenCompraRepository, times(1)).save(any(OrdenCompraEntity.class));
	}

	@Test
	@DisplayName("PUT /ordenes/{id}/desactivar - Debería retornar 404 cuando la orden a desactivar no existe")
	void deberiaRetornar404CuandoNoExisteParaDesactivar() throws Exception {
		// Arrange
		when(ordenCompraRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		mockMvc.perform(put("/ordenes/{id}/desactivar", 99L))
				.andExpect(status().isNotFound());

		verify(ordenCompraRepository, times(1)).findById(99L);
		verify(ordenCompraRepository, never()).save(any());
	}
}
