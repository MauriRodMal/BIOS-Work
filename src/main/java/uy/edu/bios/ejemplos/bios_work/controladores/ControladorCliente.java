package uy.edu.bios.ejemplos.bios_work.controladores;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import uy.edu.bios.ejemplos.bios_work.entidades.Cliente;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulante;
import uy.edu.bios.ejemplos.bios_work.excepciones.Excepcionbioswork;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioCliente;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioPostulacion;

@Controller
@RequestMapping("/cliente")
public class ControladorCliente {

    @Autowired
    private IServicioCliente servicioCliente;

    @Autowired
    private IServicioPostulacion servicioPostulacion;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/listar")
    public String listarClientes(Model model) {

        List<Cliente> clientes = servicioCliente.listar();
        model.addAttribute("cliente", clientes);

        return "cliente/listar-clientes";
    }

    @GetMapping("/buscar")
    public String buscarcodigo(@RequestParam(required = false) String criterio, Model model) {

        model.addAttribute("criterio", criterio);

        if (criterio == null || criterio.trim().isEmpty()) {

            model.addAttribute("mensaje", "Debe ingresar un RUT para buscar.");
            model.addAttribute("cliente", servicioCliente.listar());

            return "cliente/listar-clientes";
        }

        Cliente cliente = servicioCliente.obtenerxrut(criterio);

        if (cliente == null) {

            model.addAttribute("mensaje", "No se encontró el cliente " + criterio + ".");
            model.addAttribute("cliente", servicioCliente.listar());

            return "cliente/listar-clientes";

        } else {

            List<Cliente> clifil = new ArrayList<>();
            clifil.add(cliente);
            model.addAttribute("cliente", clifil);
        }

        return "cliente/listar-clientes";
    }

    @GetMapping("/detalle/{rut}")
    public String datosCliente(@PathVariable("rut") String rut, Model model) {

        Cliente cliente = servicioCliente.obtenerxrut(rut);

        if (cliente == null) {

            model.addAttribute("mensaje", "No existe el cliente con el RUT: " + rut + ".");
            model.addAttribute("cliente", servicioCliente.listar());

            return "cliente/listar-clientes";
        }

        model.addAttribute("cliente", cliente);

        return "cliente/detalle-cliente";
    }

    @GetMapping("/postulantes")
    public String listarPostulantesPorCliente(@RequestParam(required = false) String nombreUsu, Principal principal, Model model) {

        if (principal == null) {
            return "redirect:/login";
        }

        List<Postulante> postulantes = servicioPostulacion.listarPorCliente(principal.getName());

        if (nombreUsu != null && !nombreUsu.trim().isEmpty()) {
            List<Postulante> postulantesFiltrados = new ArrayList<>();

            for (Postulante postulante : postulantes) {
                if (postulante.getNombreUsu().toLowerCase().contains(nombreUsu.trim().toLowerCase())) {
                    postulantesFiltrados.add(postulante);
                }
            }

            postulantes = postulantesFiltrados;
        }

        Map<String, List<Postulacion>> postulacionesPorPostulante = new LinkedHashMap<>();

        for (Postulante postulante : postulantes) {

            List<Postulacion> postulacionesDelCliente = postulante.getPostulaciones().stream()
                    .filter(postulacion -> postulacion.getOferta() != null && postulacion.getOferta().getCliente() != null && postulacion.getOferta().getCliente().getNombreUsu().equals(principal.getName()))
                    .toList();

            postulacionesPorPostulante.put(postulante.getNombreUsu(), postulacionesDelCliente);
        }

        model.addAttribute("postulaciones", postulacionesPorPostulante);
        model.addAttribute("postulantes", postulantes);
        model.addAttribute("nombreUsu", nombreUsu);

        return "postulacion/listar-postulantes-cliente";
    }

    @GetMapping("/agregar")
    public String agregarClienteGet(@ModelAttribute Cliente cliente, Model model) {

        model.addAttribute("accion", "/cliente/agregar");

        return "cliente/agregar-cliente";
    }

    @PostMapping("/agregar")
    public String agregarClientePost(@ModelAttribute @Valid Cliente cliente, BindingResult resultado, Model model, RedirectAttributes attributes) {

        model.addAttribute("accion", "/cliente/agregar");

        if (resultado.hasErrors()) {
            return "cliente/agregar-cliente";
        }

        try {

            if (cliente.getRepclaveUsu() == null || !cliente.getRepclaveUsu().equals(cliente.getClaveUsu())) {
                throw new Exception("Las contraseñas no coinciden.");
            }

            cliente.setClaveUsu(passwordEncoder.encode(cliente.getClaveUsu()));
            servicioCliente.agregar(cliente);
            attributes.addFlashAttribute("mensaje", "El cliente fue agregado correctamente.");

            return "redirect:/cliente/listar";

        } catch (Exception e) {

            model.addAttribute("mensaje", "Error! - " + e.getMessage());

            return "cliente/agregar-cliente";
        }
    }

    @GetMapping("/modificar/{nombreUsu}")
    public String modificarGet(@PathVariable String nombreUsu, Model model) {

        Cliente cliente = servicioCliente.obtener(nombreUsu);

        if (cliente == null) {

            model.addAttribute("mensaje", "No existe el cliente: " + nombreUsu + ".");
            model.addAttribute("cliente", servicioCliente.listar());

            return "cliente/listar-clientes";
        }

        String contrasenaFalsa = UUID.randomUUID().toString();

        model.addAttribute("accion", "/cliente/modificar");
        model.addAttribute("deshabilitarClave", true);
        model.addAttribute("contrasenaFalsa", contrasenaFalsa);
        model.addAttribute("cliente", cliente);

        return "cliente/modificar-cliente";
    }

    @PostMapping("/modificar")
    public String modificarPost(@ModelAttribute("cliente") @Valid Cliente cliente, BindingResult resultado, RedirectAttributes attributes, @RequestParam("contrasenaFalsa") String contrasenaFalsa, @RequestParam("nuevaClaveUsu") String nuevaClaveUsu, Model model) {

        if (resultado.hasErrors()) {
            model.addAttribute("accion", "/cliente/modificar");
            model.addAttribute("deshabilitarClave", true);
            model.addAttribute("contrasenaFalsa", contrasenaFalsa);
            return "cliente/modificar-cliente";
        }

        boolean ingresarNuevaClave = nuevaClaveUsu != null && !nuevaClaveUsu.isBlank();
        boolean ingresarRepeticion = cliente.getRepclaveUsu() != null && !cliente.getRepclaveUsu().isBlank();

        if (!ingresarNuevaClave && ingresarRepeticion) {
            resultado.rejectValue("claveUsu", "error.cliente", "Debe ingresar la nueva contraseña.");
        } else if (ingresarNuevaClave && !nuevaClaveUsu.equals(cliente.getRepclaveUsu())) {
            resultado.rejectValue("repclaveUsu", "error.cliente", "Las contraseñas no coinciden.");
        }

        if (resultado.hasErrors()) {
            model.addAttribute("accion", "/cliente/modificar");
            model.addAttribute("deshabilitarClave", true);
            model.addAttribute("contrasenaFalsa", contrasenaFalsa);
            return "cliente/modificar-cliente";
        }

        try {
            
            Cliente clienteEnBD = servicioCliente.obtener(cliente.getNombreUsu());

            if (clienteEnBD == null) {
                throw new Exception("No se encontró el cliente en la base de datos.");
            }

            clienteEnBD.setRut(cliente.getRut());
            clienteEnBD.setNombre(cliente.getNombre());
            clienteEnBD.setUrlWeb(cliente.getUrlWeb());

            if (ingresarNuevaClave) {
                clienteEnBD.setClaveUsu(passwordEncoder.encode(nuevaClaveUsu));
            }

            servicioCliente.modificar(clienteEnBD);

            attributes.addFlashAttribute("mensaje", "El cliente fue modificado correctamente.");
            return "redirect:/cliente/listar";

        } catch (Exception e) {
            model.addAttribute("mensaje", "Error! - " + e.getMessage());
            model.addAttribute("accion", "/cliente/modificar");
            model.addAttribute("deshabilitarClave", true);
            model.addAttribute("contrasenaFalsa", contrasenaFalsa);
            return "cliente/modificar-cliente";
        }
    }

    @GetMapping("/eliminar/{nombreUsu}")
    public String eliminarGet(@PathVariable String nombreUsu, Model model) {

        Cliente cliente = servicioCliente.obtener(nombreUsu);

        if (cliente == null) {

            model.addAttribute("mensaje", "No existe el cliente: " + nombreUsu + ".");
            model.addAttribute("cliente", servicioCliente.listar());

            return "cliente/listar-clientes";
        }

        model.addAttribute("cliente", cliente);

        return "cliente/eliminar-cliente";
    }

    @PostMapping("/eliminar")
    public String eliminarPost(@RequestParam("nombreUsu") String nombreUsu, RedirectAttributes attributes, Model model) {

        try {

            servicioCliente.eliminar(nombreUsu);

            attributes.addFlashAttribute("mensaje", "La operación sobre el cliente se realizó correctamente.");

            return "redirect:/cliente/listar";

        } catch (Excepcionbioswork e) {

            model.addAttribute("mensaje", "Error! - " + e.getMessage());
            model.addAttribute("cliente", servicioCliente.obtener(nombreUsu));

            return "cliente/eliminar-cliente";
        }
    }
}