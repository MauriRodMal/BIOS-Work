package uy.edu.bios.ejemplos.bios_work.controladores;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uy.edu.bios.ejemplos.bios_work.entidades.OfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulacion;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulante;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioArea;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioOfertaTrabajo;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioPostulacion;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioPostulante;

@Controller
@RequestMapping("/postulaciones")
public class ControladorPostulacion {

    @Autowired
    private IServicioPostulacion servicioPostulacion;

    @Autowired
    private IServicioOfertaTrabajo servicioOfertaTrabajo;

    @Autowired
    private IServicioPostulante servicioPostulante;

    @Autowired
    private IServicioArea servicioArea;

    @GetMapping("/listar-ofertas")
    public String listarOfertas(@RequestParam(required = false) Integer area, @RequestParam(required = false) String busqueda, @RequestParam(required = false) String estadoPostulacion, Principal principal, Model model) {

        List<OfertaTrabajo> ofertas = servicioOfertaTrabajo.filtrarOfertas(area, busqueda);

        ofertas = ofertas.stream().filter(o -> o.isActivo()).collect(Collectors.toList());

        if (principal != null) {

            Postulante postulante = servicioPostulante.buscar(principal.getName());

            if (postulante != null) {

                List<Integer> ofertasPostuladas = servicioPostulacion.obtenerIdsOfertasPostuladas(postulante);

                if ("postulado".equals(estadoPostulacion)) {
                    ofertas = ofertas.stream().filter(o -> ofertasPostuladas.contains(o.getCodigo())).collect(Collectors.toList());
                } else if ("sinPostular".equals(estadoPostulacion)) {
                    ofertas = ofertas.stream() .filter(o -> !ofertasPostuladas.contains(o.getCodigo())).collect(Collectors.toList());
                }
            }
        }

        model.addAttribute("ofertas", ofertas);
        model.addAttribute("areas", servicioArea.listar());
        model.addAttribute("area", area);
        model.addAttribute("busqueda", busqueda);
        model.addAttribute("estadoPostulacion", estadoPostulacion);
        return "ofertatrabajo/listar-ofertas-postulante";
    }

    @GetMapping("/detalle-postulacion/{codigo}")
    public String detallePostulacion(@PathVariable("codigo") Integer codigo, Model model, RedirectAttributes redirectAttributes) {

        OfertaTrabajo ofertaTrabajo = servicioOfertaTrabajo.obtener(codigo);

        if (ofertaTrabajo == null || !ofertaTrabajo.isActivo() || !ofertaTrabajo.getFechaCierre().isAfter(LocalDate.now())) {
            redirectAttributes.addFlashAttribute("mensaje", "La oferta de trabajo no existe o ya no se encuentra vigente.");
            return "redirect:/postulaciones/listar-ofertas";
        }

        model.addAttribute("ofertatrabajo", ofertaTrabajo);
        return "ofertatrabajo/detalle-oferta-postulante";
    }

    @GetMapping("/mispostulaciones")
    public String misPostulaciones(Principal principal, Model model, RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/postulaciones/listar-ofertas";
        }

        String nombreUsuario = principal.getName();
        Postulante postulante = servicioPostulante.buscar(nombreUsuario);

        if (postulante == null) {
            redirectAttributes.addFlashAttribute("mensaje", "No se encontró el postulante.");
            return "redirect:/postulaciones/listar-ofertas";
        }

        List<Postulacion> postulaciones = servicioPostulacion.listarPorPostulante(postulante);

        postulaciones = postulaciones.stream().filter(p -> p.getOferta() != null && p.getOferta().isActivo()).collect(Collectors.toList());

        model.addAttribute("postulaciones", postulaciones);
        return "postulacion/mis-postulaciones-postulante";
    }

    @GetMapping("/mispostulaciones/detalle/{codigo}")
    public String detalleMiPostulacion(@PathVariable("codigo") Integer codigo, Principal principal, Model model, RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        Postulante postulante = servicioPostulante.buscar(principal.getName());

        if (postulante == null) {
            redirectAttributes.addFlashAttribute("mensaje", "No se encontró el postulante.");
            return "redirect:/postulaciones/listar-ofertas";
        }

        OfertaTrabajo ofertaTrabajo = servicioOfertaTrabajo.obtener(codigo);

        if (ofertaTrabajo == null) {
            redirectAttributes.addFlashAttribute("mensaje", "No existe la oferta de trabajo.");
            return "redirect:/postulaciones/mispostulaciones";
        }

        boolean estaPostulado = servicioPostulacion.listarPorPostulante(postulante).stream().anyMatch(p -> p.getOferta().getCodigo().equals(codigo));

        if (!estaPostulado) {
            redirectAttributes.addFlashAttribute("mensaje", "No tienes una postulación registrada para esta oferta.");
            return "redirect:/postulaciones/mispostulaciones";
        }

        model.addAttribute("ofertatrabajo", ofertaTrabajo);

        return "postulacion/detalle-mi-postulacion-postulante";
    }

    @PostMapping("/crear/{idOferta}")
    public String crearPostulacion(@PathVariable("idOferta") Integer idOferta, Model model, Principal principal, RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        String nombreUsuario = principal.getName();
        Postulante postulante = servicioPostulante.buscar(nombreUsuario);

        if (postulante == null) {
            redirectAttributes.addFlashAttribute("mensaje", "No se encontró el postulante con el usuario: " + nombreUsuario);
            return "redirect:/postulaciones/listar-ofertas";
        }

        OfertaTrabajo oferta = servicioOfertaTrabajo.obtener(idOferta);

        if (oferta == null || !oferta.isActivo() || !oferta.getFechaCierre().isAfter(LocalDate.now())) {
            redirectAttributes.addFlashAttribute("mensaje", "La oferta de trabajo no existe o ya no se encuentra vigente.");
            return "redirect:/postulaciones/listar-ofertas";
        }

        if (servicioPostulacion.existe(postulante, oferta)) {
            redirectAttributes.addFlashAttribute("mensaje", "Ya te has postulado a esta oferta anteriormente.");
            return "redirect:/postulaciones/listar-ofertas";
        }

        LocalDate fecha = LocalDate.now();

        List<Postulacion> postulacionesVigentes = servicioPostulacion.listarPorPostulante(postulante).stream()
            .filter(p -> p.getOferta().isActivo() && p.getOferta().getFechaCierre().isAfter(fecha))
            .collect(Collectors.toList());

        if (postulacionesVigentes.size() >= 3) {
            redirectAttributes.addFlashAttribute("mensaje", "No puedes postularte a más de 3 ofertas vigentes.");
            return "redirect:/postulaciones/listar-ofertas";
        }

        Postulacion postulacion = new Postulacion();
        postulacion.setOferta(oferta);
        postulacion.setPostulante(postulante);
        servicioPostulacion.agregar(postulacion);
        redirectAttributes.addFlashAttribute("mensaje", "¡Tu postulación fue registrada correctamente!");
        return "redirect:/postulaciones/listar-ofertas";
    }

    @PostMapping("/eliminar/{idPostulacion}")
    public String eliminarPostulacion(@PathVariable("idPostulacion") Integer idPostulacion, Principal principal, RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        String nombreUsuario = principal.getName();
        Postulacion postulacion = servicioPostulacion.buscarPorId(idPostulacion);

        if (postulacion == null) {
            redirectAttributes.addFlashAttribute("mensaje", "La postulación no existe.");
            return "redirect:/postulaciones/mispostulaciones";
        }

        if (!postulacion.getPostulante().getNombreUsu().equals(nombreUsuario)) {
            redirectAttributes.addFlashAttribute("mensaje", "No tienes permiso para eliminar esta postulación.");
            return "redirect:/postulaciones/mispostulaciones";
        }

        try {
            servicioPostulacion.eliminar(idPostulacion);
            redirectAttributes.addFlashAttribute("mensaje", "Postulación eliminada correctamente.");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar la postulación: " + e.getMessage());
        }

        return "redirect:/postulaciones/mispostulaciones";
    }
}