package s3.mascotas.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import s3.mascotas.dto.OrdenCompraRequestDTO;
import s3.mascotas.dto.OrdenCompraResponseDTO;
import s3.mascotas.entity.OrdenCompraEntity;
import s3.mascotas.repository.OrdenCompraRepository;

@Service
public class OrdenService {

	private final OrdenCompraRepository ordenCompraRepository;

	public OrdenService(OrdenCompraRepository ordenCompraRepository) {

		this.ordenCompraRepository = ordenCompraRepository;
	}

	public List<OrdenCompraResponseDTO> obtenerTodas() {

		return ordenCompraRepository.findAll().stream().map(this::toDTO).toList();
	}

	public OrdenCompraResponseDTO obtenerPorId(Long id) {

		Optional<OrdenCompraEntity> orden = ordenCompraRepository.findById(id);
		return orden.map(this::toDTO).orElse(null);
	}

	public List<OrdenCompraResponseDTO> buscarPorProductoParcial(String producto) {

		return ordenCompraRepository.findByProductoContaining(producto).stream().map(this::toDTO).toList();
	}

	public List<OrdenCompraResponseDTO> obtenerOrdenesActivasJPQL() {

		return ordenCompraRepository.obtenerOrdenesActivasJPQL().stream().map(this::toDTO).toList();
	}

	public List<OrdenCompraResponseDTO> buscarPorEstadoJPQL(String estado) {

		return ordenCompraRepository.buscarPorEstadoJPQL(estado).stream().map(this::toDTO).toList();
	}

	public List<OrdenCompraResponseDTO> buscarPorCategoriaJPQL(String categoria) {

		return ordenCompraRepository.buscarPorCategoriaJPQL(categoria).stream().map(this::toDTO).toList();
	}

	public List<OrdenCompraResponseDTO> obtenerOrdenesActivasNativo() {

		return ordenCompraRepository.obtenerOrdenesActivasNativo().stream().map(this::toDTO).toList();
	}

	public List<OrdenCompraResponseDTO> buscarPorEstadoNativo(String estado) {

		return ordenCompraRepository.buscarPorEstadoNativo(estado).stream().map(this::toDTO).toList();
	}

	public List<OrdenCompraResponseDTO> buscarPorCategoriaNativo(String categoria) {

		return ordenCompraRepository.buscarPorCategoriaNativo(categoria).stream().map(this::toDTO).toList();
	}

	public OrdenCompraResponseDTO crearOrden(OrdenCompraRequestDTO ordenRequest) {

		OrdenCompraEntity orden = new OrdenCompraEntity();
		orden.setProducto(ordenRequest.getProducto());
		orden.setCategoria(ordenRequest.getCategoria());
		orden.setCantidad(ordenRequest.getCantidad());
		orden.setPrecioUnitario(ordenRequest.getPrecioUnitario());
		orden.setTotal(ordenRequest.getCantidad() * ordenRequest.getPrecioUnitario());
		orden.setEstado("CREADA");
		orden.setFechaCreacion(LocalDateTime.now());
		orden.setActivo(1);

		OrdenCompraEntity ordenGuardada = ordenCompraRepository.save(orden);
		return toDTO(ordenGuardada);
	}

	public OrdenCompraResponseDTO actualizarOrden(Long id, OrdenCompraRequestDTO ordenRequest) {

		Optional<OrdenCompraEntity> ordenOptional = ordenCompraRepository.findById(id);

		if (ordenOptional.isEmpty()) {

			return null;
		}

		OrdenCompraEntity orden = ordenOptional.get();
		orden.setProducto(ordenRequest.getProducto());
		orden.setCategoria(ordenRequest.getCategoria());
		orden.setCantidad(ordenRequest.getCantidad());
		orden.setPrecioUnitario(ordenRequest.getPrecioUnitario());
		orden.setTotal(ordenRequest.getCantidad() * ordenRequest.getPrecioUnitario());

		OrdenCompraEntity ordenActualizada = ordenCompraRepository.save(orden);
		return toDTO(ordenActualizada);
	}

	public boolean eliminarOrden(Long id) {

		if (ordenCompraRepository.existsById(id)) {
			ordenCompraRepository.deleteById(id);
			return true;
		}

		return false;
	}

	public boolean eliminarOrdenLogica(Long id) {

		Optional<OrdenCompraEntity> ordenOptional = ordenCompraRepository.findById(id);

		if (ordenOptional.isEmpty()) {

			return false;
		}

		OrdenCompraEntity orden = ordenOptional.get();
		orden.setActivo(0);
		ordenCompraRepository.save(orden);

		return true;
	}

	private OrdenCompraResponseDTO toDTO(OrdenCompraEntity orden) {

		return new OrdenCompraResponseDTO(orden.getId(), orden.getProducto(), orden.getCategoria(),
				orden.getCantidad(), orden.getPrecioUnitario(), orden.getTotal(), orden.getEstado());
	}
}
