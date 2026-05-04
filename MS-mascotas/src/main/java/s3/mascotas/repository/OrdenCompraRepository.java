package s3.mascotas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import s3.mascotas.entity.OrdenCompraEntity;

@Repository
public interface OrdenCompraRepository extends JpaRepository<OrdenCompraEntity, Long> {

	List<OrdenCompraEntity> findByProductoContaining(String producto);

	// JPQL
	@Query("SELECT o FROM OrdenCompraEntity o WHERE o.activo = 1")
	List<OrdenCompraEntity> obtenerOrdenesActivasJPQL();

	@Query("SELECT o FROM OrdenCompraEntity o WHERE o.estado = :estado AND o.activo = 1")
	List<OrdenCompraEntity> buscarPorEstadoJPQL(@Param("estado") String estado);

	@Query("SELECT o FROM OrdenCompraEntity o WHERE o.categoria = :categoria AND o.activo = 1 ORDER BY o.fechaCreacion DESC")
	List<OrdenCompraEntity> buscarPorCategoriaJPQL(@Param("categoria") String categoria);

	// SQL Nativo
	@Query(value = "SELECT * FROM ordenes_compra WHERE activo = 1", nativeQuery = true)
	List<OrdenCompraEntity> obtenerOrdenesActivasNativo();

	@Query(value = "SELECT * FROM ordenes_compra WHERE activo = 1 AND estado = :estado", nativeQuery = true)
	List<OrdenCompraEntity> buscarPorEstadoNativo(@Param("estado") String estado);

	@Query(value = "SELECT * FROM ordenes_compra WHERE activo = 1 AND categoria = :categoria ORDER BY fecha_creacion DESC", nativeQuery = true)
	List<OrdenCompraEntity> buscarPorCategoriaNativo(@Param("categoria") String categoria);
}
