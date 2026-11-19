package uy.edu.bios.ejemplos.bios_work.repositorios;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulante;

public interface IRepositorioPostulante extends JpaRepository<Postulante, String> {

    @Override
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"rol"})
    List<Postulante> findAll();

    @Override
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"rol"})
    Optional<Postulante> findById(String nomUsu);

    @Query("SELECT p.postulante FROM Postulacion p")
    List<Postulante> findAllPostulantesConPostulaciones();

    @Query("SELECT p.postulante FROM Postulacion p WHERE p.oferta.cliente.nombreUsu = :nombreCliente")
    List<Postulante> findPostulantesPorCliente(@Param("nombreCliente") String nombreCliente);

    List<Postulante> findByNombreUsuContainingIgnoreCase(String nombreUsu);
}
