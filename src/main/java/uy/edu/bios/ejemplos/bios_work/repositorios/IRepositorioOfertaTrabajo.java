package uy.edu.bios.ejemplos.bios_work.repositorios;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;

public interface IRepositorioOfertaTrabajo extends JpaRepository<OfertaTrabajo, Integer>, JpaSpecificationExecutor<OfertaTrabajo> {

    @Override
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"area", "cliente"})
    List<OfertaTrabajo> findAll();

    @Override
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"area", "cliente"})
    List<OfertaTrabajo> findAll(Specification<OfertaTrabajo> spec);

    @Override
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"area"})
    Optional<OfertaTrabajo> findById(Integer id);

    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"area"})
    List<OfertaTrabajo> findAllByOrderByArea_Nombre();

    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"area"})
    List<OfertaTrabajo> findByActivoTrueAndArea_codigoArea(Integer codigoArea);

    @Query("SELECT o FROM OfertaTrabajo o WHERE o.activo = true AND o.fechaCierre > CURRENT_DATE")
    List<OfertaTrabajo> findVigentes();

    @Query("SELECT o FROM OfertaTrabajo o WHERE o.cliente.nombreUsu = :nombreUsu AND o.activo = true AND o.fechaCierre > CURRENT_DATE")
    List<OfertaTrabajo> findVigentesByCliente(@Param("nombreUsu") String nombreUsu);

    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"cliente"})
    List<OfertaTrabajo> findByCliente_nombreUsu(String nombreUsu);
}
