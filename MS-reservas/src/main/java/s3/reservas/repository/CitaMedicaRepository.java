package s3.reservas.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import s3.reservas.entity.CitaMedicaEntity;

@Repository
public interface CitaMedicaRepository extends JpaRepository<CitaMedicaEntity, Long> {

	List<CitaMedicaEntity> findByMedicoContaining(String medico);

	List<CitaMedicaEntity> findByMedicoAndFechaAndHoraAndEstado(String medico, LocalDate fecha, LocalTime hora, String estado);

	// JPQL
	@Query("SELECT c FROM CitaMedicaEntity c WHERE c.activo = 1")
	List<CitaMedicaEntity> obtenerCitasActivasJPQL();

	@Query("SELECT c FROM CitaMedicaEntity c WHERE c.medico LIKE %:medico% AND c.activo = 1")
	List<CitaMedicaEntity> buscarPorMedicoJPQL(@Param("medico") String medico);

	@Query("SELECT c FROM CitaMedicaEntity c WHERE c.fecha = :fecha AND c.activo = 1 ORDER BY c.hora ASC")
	List<CitaMedicaEntity> buscarPorFechaJPQL(@Param("fecha") LocalDate fecha);

	// SQL Nativo
	@Query(value = "SELECT * FROM citas_medicas WHERE activo = 1", nativeQuery = true)
	List<CitaMedicaEntity> obtenerCitasActivasNativo();

	@Query(value = "SELECT * FROM citas_medicas WHERE activo = 1 AND medico LIKE '%' || :medico || '%'", nativeQuery = true)
	List<CitaMedicaEntity> buscarPorMedicoNativo(@Param("medico") String medico);

	@Query(value = "SELECT * FROM citas_medicas WHERE activo = 1 AND fecha = :fecha ORDER BY hora ASC", nativeQuery = true)
	List<CitaMedicaEntity> buscarPorFechaNativo(@Param("fecha") LocalDate fecha);
}
