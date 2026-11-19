package uy.edu.bios.ejemplos.bios_work.repositorios;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.JpaRepository;
import uy.edu.bios.ejemplos.bios_work.entidades.Consultor;

public interface IRepositorioConsultor  extends JpaRepository<Consultor, String>{

    @Override
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = { "rol" })
    List<Consultor> findAll();

    @Override
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = { "rol" })
    Optional<Consultor> findById(String id);

    List<Consultor> findByNombreUsuContainingIgnoreCase(String nombreUsu);
}



