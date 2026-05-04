package s3.mascotas.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import s3.mascotas.dto.OrdenCompraRequestDTO;
import s3.mascotas.dto.OrdenCompraResponseDTO;
import s3.mascotas.service.OrdenService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/ordenes")
public class OrdenController {

	private final OrdenService ordenService;

	public OrdenController(OrdenService ordenService) {

		this.ordenService = ordenService;
	}

	@GetMapping
	public ResponseEntity<List<OrdenCompraResponseDTO>> obtenerTodas() {

		List<OrdenCompraResponseDTO> ordenes = ordenService.obtenerTodas();
		ordenes.forEach(this::agregarLinks);
		return ResponseEntity.ok(ordenes);
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {

		OrdenCompraResponseDTO orden = ordenService.obtenerPorId(id);

		if (orden == null) {

			return ResponseEntity.notFound().build();
		}

		agregarLinks(orden);
		return ResponseEntity.ok(orden);
	}

	@GetMapping("/buscar-parcial")
	public ResponseEntity<List<OrdenCompraResponseDTO>> buscarPorProductoParcial(@RequestParam String producto) {

		List<OrdenCompraResponseDTO> ordenes = ordenService.buscarPorProductoParcial(producto);
		ordenes.forEach(this::agregarLinks);
		return ResponseEntity.ok(ordenes);
	}

	@GetMapping("/jpql/activas")
	public ResponseEntity<List<OrdenCompraResponseDTO>> obtenerActivasJPQL() {

		List<OrdenCompraResponseDTO> ordenes = ordenService.obtenerOrdenesActivasJPQL();
		ordenes.forEach(this::agregarLinks);
		return ResponseEntity.ok(ordenes);
	}

	@GetMapping("/jpql/estado")
	public ResponseEntity<List<OrdenCompraResponseDTO>> buscarPorEstadoJPQL(@RequestParam String estado) {

		List<OrdenCompraResponseDTO> ordenes = ordenService.buscarPorEstadoJPQL(estado);
		ordenes.forEach(this::agregarLinks);
		return ResponseEntity.ok(ordenes);
	}

	@GetMapping("/jpql/categoria")
	public ResponseEntity<List<OrdenCompraResponseDTO>> buscarPorCategoriaJPQL(@RequestParam String categoria) {

		List<OrdenCompraResponseDTO> ordenes = ordenService.buscarPorCategoriaJPQL(categoria);
		ordenes.forEach(this::agregarLinks);
		return ResponseEntity.ok(ordenes);
	}

	@GetMapping("/nativo/activas")
	public ResponseEntity<List<OrdenCompraResponseDTO>> obtenerActivasNativo() {

		List<OrdenCompraResponseDTO> ordenes = ordenService.obtenerOrdenesActivasNativo();
		ordenes.forEach(this::agregarLinks);
		return ResponseEntity.ok(ordenes);
	}

	@GetMapping("/nativo/estado")
	public ResponseEntity<List<OrdenCompraResponseDTO>> buscarPorEstadoNativo(@RequestParam String estado) {

		List<OrdenCompraResponseDTO> ordenes = ordenService.buscarPorEstadoNativo(estado);
		ordenes.forEach(this::agregarLinks);
		return ResponseEntity.ok(ordenes);
	}

	@GetMapping("/nativo/categoria")
	public ResponseEntity<List<OrdenCompraResponseDTO>> buscarPorCategoriaNativo(@RequestParam String categoria) {

		List<OrdenCompraResponseDTO> ordenes = ordenService.buscarPorCategoriaNativo(categoria);
		ordenes.forEach(this::agregarLinks);
		return ResponseEntity.ok(ordenes);
	}

	@PostMapping
	public ResponseEntity<OrdenCompraResponseDTO> crearOrden(@Valid @RequestBody OrdenCompraRequestDTO ordenRequest) {

		OrdenCompraResponseDTO ordenCreada = ordenService.crearOrden(ordenRequest);
		agregarLinks(ordenCreada);
		return ResponseEntity.status(HttpStatus.CREATED).body(ordenCreada);
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> actualizarOrden(@PathVariable Long id,
			@Valid @RequestBody OrdenCompraRequestDTO ordenRequest) {

		OrdenCompraResponseDTO ordenActualizada = ordenService.actualizarOrden(id, ordenRequest);

		if (ordenActualizada == null) {

			return ResponseEntity.notFound().build();
		}

		agregarLinks(ordenActualizada);
		return ResponseEntity.ok(ordenActualizada);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> eliminarOrden(@PathVariable Long id) {

		boolean eliminado = ordenService.eliminarOrden(id);

		if (!eliminado) {

			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.noContent().build();
	}

	@PutMapping("/{id}/desactivar")
	public ResponseEntity<?> desactivarOrden(@PathVariable Long id) {

		boolean desactivado = ordenService.eliminarOrdenLogica(id);

		if (!desactivado) {

			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.noContent().build();
	}

	private void agregarLinks(OrdenCompraResponseDTO orden) {
		orden.add(linkTo(methodOn(OrdenController.class).obtenerPorId(orden.getId())).withSelfRel());
		orden.add(linkTo(methodOn(OrdenController.class).obtenerTodas()).withRel("ordenes"));
		orden.add(linkTo(methodOn(OrdenController.class).actualizarOrden(orden.getId(), null)).withRel("actualizar"));
		orden.add(linkTo(methodOn(OrdenController.class).eliminarOrden(orden.getId())).withRel("eliminar"));
		orden.add(linkTo(methodOn(OrdenController.class).desactivarOrden(orden.getId())).withRel("desactivar"));
	}
}
