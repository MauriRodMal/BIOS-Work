package uy.edu.bios.ejemplos.bios_work.repositorios.Especificaciones;
import org.springframework.data.jpa.domain.Specification;
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;

public class OfertaTrabajoSpecifications {

    public static Specification<OfertaTrabajo> conEstadoActivo() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("activo"), true);
    }

    public static Specification<OfertaTrabajo> porArea(Integer areaId) {
        return (root, query, criteriaBuilder) -> {
            if (areaId == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                root.get("area").get("codigoArea"), areaId);
        };
    }

    public static Specification<OfertaTrabajo> porBusqueda(String busqueda) {
        return (root, query, criteriaBuilder) -> {
            if (busqueda == null || busqueda.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String busquedaLike = "%" + busqueda.trim().toLowerCase() + "%";

            var porTitulo = criteriaBuilder.like(criteriaBuilder.lower(root.get("titulo")), busquedaLike);

            try {
                Integer codigo = Integer.valueOf(busqueda.trim());

                return criteriaBuilder.or(porTitulo, criteriaBuilder.equal(root.get("codigo"), codigo));

            } catch (NumberFormatException e) {
                return porTitulo;
            }
        };
    }
}