package uy.edu.bios.ejemplos.bios_work.repositorios;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.JpaRepository;
import uy.edu.bios.ejemplos.bios_work.entidades.Cliente;

public interface IRepositorioCliente extends JpaRepository<Cliente, String> {

    @Override
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"rol"})
    List<Cliente> findAll();

    @Override
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"rol"})
    Optional<Cliente> findById(String nombreUsu);

    Cliente findByRut(String rut);

    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"rol"})
    List<Cliente> findByActivoTrue();

    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = {"rol"})
    Cliente findByRutAndActivoTrue(String rut);
}
