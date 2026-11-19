package uy.edu.bios.ejemplos.bios_work.repositorios;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulacion;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulante;
 
public interface IRepositorioPostulacion extends JpaRepository<Postulacion, Integer> {
   
    @EntityGraph(type = EntityGraphType.LOAD, attributePaths = { "postulante", "oferta", "oferta.cliente" })
    List<Postulacion> findByPostulante_NombreUsu(String nomUsu);
 
    @EntityGraph(attributePaths = { "postulante", "oferta", "oferta.cliente" })
    List<Postulacion> findByOferta_Cliente_NombreUsu(String nombreCliente);
 
    @Query("SELECT DISTINCT p.postulante FROM Postulacion p " + "JOIN p.oferta o " + "JOIN o.cliente c " + "WHERE (:nombreCliente IS NULL OR c.nombreUsu = :nombreCliente)")    
    List<Postulante> findPostulantesPorCliente(@Param("nombreCliente") String nombreCliente);
    List<Postulacion> findByPostulante(Postulante postulante);
 
    @Query("SELECT p.oferta.codigo FROM Postulacion p WHERE p.postulante = :postulante")
    List<Integer> obtenerIdsOfertasPostuladas(@Param("postulante") Postulante postulante);
 
    Optional<Postulacion> findByOfertaAndPostulante(OfertaTrabajo oferta, Postulante postulante);

    void deleteByPostulante_NombreUsu(String nomUsu);
 
    List<Postulacion> findByOferta_Codigo(Integer codigo);

    List<Postulacion> findByOferta(OfertaTrabajo oferta);
 
}