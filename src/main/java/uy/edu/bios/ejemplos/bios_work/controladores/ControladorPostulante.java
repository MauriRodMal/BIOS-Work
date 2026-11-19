package uy.edu.bios.ejemplos.bios_work.controladores;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import uy.edu.bios.ejemplos.bios_work.entidades.Postulante;
import uy.edu.bios.ejemplos.bios_work.excepciones.ExcepcionNoExiste;
import uy.edu.bios.ejemplos.bios_work.servicios.IServicioPostulante;

@Controller
@RequestMapping("/postulante")
public class ControladorPostulante {

    @Autowired
    private IServicioPostulante servicioPostulante;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Validator validator;

    private static final String CARPETA_ARCHIVOS = "C:/ArchivosSubidos";

    private static final String[] DEPARTAMENTOS = {
        "Artigas", "Canelones", "Cerro Largo", "Colonia", "Durazno", "Flores",
        "Florida", "Lavalleja", "Maldonado", "Montevideo", "Paysandú", "Río Negro",
        "Rivera", "Rocha", "Salto", "San José", "Soriano", "Tacuarembó", "Treinta y Tres"
    };

    private void agregarDepartamentos(Model model) {
        model.addAttribute("departamentos", DEPARTAMENTOS);
    }

    private void prepararFormulario(Model model, String contrasenaFalsa) {
        agregarDepartamentos(model);
        model.addAttribute("accion", "/postulante/informacion-postulante");
        model.addAttribute("deshabilitarClave", true);
        model.addAttribute("contrasenaFalsa", contrasenaFalsa);
    }

    private String guardarArchivo(MultipartFile archivo, String extensionPermitida) throws IOException {

        String nombreOriginal = archivo.getOriginalFilename();

        if (nombreOriginal == null || !nombreOriginal.toLowerCase().endsWith(extensionPermitida)) {
            throw new IOException("El archivo seleccionado no tiene un formato válido.");
        }

        Path carpeta = Paths.get(CARPETA_ARCHIVOS);
        Files.createDirectories(carpeta);

        String nombreArchivo = UUID.randomUUID().toString() + extensionPermitida;
        Path destino = carpeta.resolve(nombreArchivo);

        archivo.transferTo(destino.toFile());

        return nombreArchivo;
    }

    @GetMapping("/subidos/{archivo}")
    public void verArchivo(@PathVariable String archivo, Principal principal, Authentication authentication, HttpServletResponse response) throws IOException {

        if (principal == null || authentication == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        boolean esPostulante = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("Postulante"));
        boolean esCliente = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("Cliente"));
        boolean autorizado = false;

        if (esPostulante) {
            Postulante postulante = servicioPostulante.buscar(principal.getName());

            if (postulante != null) {
                autorizado = archivo.equals(postulante.getNombreCv()) || archivo.equals(postulante.getNombreFoto());
            }

        } else if (esCliente) {
            List<Postulante> postulantes = servicioPostulante.listarPorCliente(principal.getName());
            autorizado = postulantes.stream().anyMatch(p -> archivo.equals(p.getNombreCv()) || archivo.equals(p.getNombreFoto()));
        }

        if (!autorizado) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "No tienes permiso para acceder a este archivo.");
            return;
        }

        Path carpeta = Paths.get(CARPETA_ARCHIVOS).toAbsolutePath().normalize();
        Path file = carpeta.resolve(archivo).normalize();

        if (!file.startsWith(carpeta) || !Files.exists(file) || !Files.isRegularFile(file)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Archivo no encontrado");
            return;
        }

        String tipoContenido = Files.probeContentType(file);

        if (tipoContenido == null) {
            tipoContenido = "application/octet-stream";
        }

        response.setContentType(tipoContenido);
        response.setHeader("Content-Disposition", "inline; filename=\"" + file.getFileName() + "\"");

        try (var in = Files.newInputStream(file); var out = response.getOutputStream()) {
            in.transferTo(out);
        }
    }

    @GetMapping("/detalle/{nombreUsu}")
    public String mostrarDetalle(@PathVariable("nombreUsu") String nombreUsu, Principal principal, Model model, HttpServletResponse response) throws IOException {

        if (principal == null) {
            return "redirect:/login";
        }

        List<Postulante> postulantes = servicioPostulante.listarPorCliente(principal.getName());

        Postulante postulante = postulantes.stream()
                .filter(p -> p.getNombreUsu().equals(nombreUsu))
                .findFirst()
                .orElse(null);

        if (postulante == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontró el postulante o no tienes permiso para consultar su información.");
            return null;
        }

        model.addAttribute("postulante", postulante);

        return "postulante/detalle-postulante-cliente";
    }

    @GetMapping("/registrarpostulante")
    public String mostrarRegistrarPostulante(@ModelAttribute Postulante postulante, Model model) {

        agregarDepartamentos(model);
        return "postulante/registrar-postulante";
    }

    @PostMapping("/registrarpostulante")
    public String procesarRegistrarPostulante(@ModelAttribute @Valid Postulante postulante, BindingResult result, @RequestParam(value = "fotoFile", required = false) MultipartFile fotoFile, @RequestParam(value = "cvFile", required = false) MultipartFile cvFile, Model model, RedirectAttributes attributes) {

        agregarDepartamentos(model);

        if (result.getFieldErrors().stream().anyMatch(error -> !error.getField().equals("rol")) || result.hasGlobalErrors()) {
            return "postulante/registrar-postulante";
        }

        try {
            if (postulante.getRepclaveUsu() == null || !postulante.getRepclaveUsu().equals(postulante.getClaveUsu())) {
                throw new Exception("Las contraseñas no coinciden.");
            }

            if (postulante.getFechaNacimiento().isAfter(LocalDate.now().minusYears(18))) {
                throw new Exception("Debes tener al menos 18 años para registrarte.");
            }

            if (cvFile == null || cvFile.isEmpty()) {
                throw new Exception("Debe adjuntar su currículum vitae en formato PDF.");
            }

            if (fotoFile != null && !fotoFile.isEmpty()) {
                postulante.setNombreFoto(guardarArchivo(fotoFile, obtenerExtension(fotoFile.getOriginalFilename())));
            }

            postulante.setNombreCv(guardarArchivo(cvFile, ".pdf"));
            postulante.setClaveUsu(passwordEncoder.encode(postulante.getClaveUsu()));

            servicioPostulante.agregar(postulante);

            attributes.addFlashAttribute("mensaje", "Postulante registrado con éxito.");

            return "redirect:/login";

        } catch (Exception e) {
            model.addAttribute("mensaje", "¡ERROR! " + e.getMessage());
            return "postulante/registrar-postulante";
        }
    }

    private String obtenerExtension(String nombreArchivo) throws IOException {

        if (nombreArchivo == null) {
            throw new IOException("No se pudo identificar el formato de la fotografía.");
        }

        String nombre = nombreArchivo.toLowerCase();

        if (nombre.endsWith(".jpg") || nombre.endsWith(".jpeg")) {
            return nombre.endsWith(".jpg") ? ".jpg" : ".jpeg";
        }

        if (nombre.endsWith(".png")) {
            return ".png";
        }

        throw new IOException("La fotografía debe estar en formato JPG, JPEG o PNG.");
    }

    @GetMapping("/informacion-postulante")
    public String mostrarPostulante(Principal principal, Model model) {

        if (principal == null) {
            model.addAttribute("mensaje", "Debes ingresar a tu cuenta para ver tu información.");
            agregarDepartamentos(model);
            return "postulante/mi-perfil-postulante";
        }

        Postulante postulante = servicioPostulante.buscar(principal.getName());

        if (postulante == null) {
            model.addAttribute("mensaje", "No se encontró el postulante.");
            agregarDepartamentos(model);
            return "postulante/mi-perfil-postulante";
        }

        model.addAttribute("postulante", postulante);
        prepararFormulario(model, UUID.randomUUID().toString());

        return "postulante/mi-perfil-postulante";
    }

    @PostMapping("/informacion-postulante")
    public String actualizarPostulante(Principal principal, @ModelAttribute Postulante postulante, BindingResult result, @RequestParam(value = "fotoFile", required = false) MultipartFile fotoFile, @RequestParam(value = "cvFile", required = false) MultipartFile cvFile, @RequestParam("contrasenaFalsa") String contrasenaFalsa, Model model, RedirectAttributes attributes) {

        prepararFormulario(model, contrasenaFalsa);

        try {

            if (principal == null) {
                throw new Exception("Debes ingresar a tu cuenta para poder modificarla.");
            }

            Postulante clienteEnBD = servicioPostulante.buscar(principal.getName());

            if (clienteEnBD == null) {
                throw new Exception("No se encontró el postulante en la base de datos.");
            }

            postulante.setRol(clienteEnBD.getRol());
            postulante.setNombreFoto(clienteEnBD.getNombreFoto());
            postulante.setNombreCv(clienteEnBD.getNombreCv());

            for (var error : validator.validate(postulante)) {
                result.rejectValue(error.getPropertyPath().toString(), "validacion", error.getMessage());
            }

            if (postulante.getFechaNacimiento() != null && !result.hasFieldErrors("fechaNacimiento") && postulante.getFechaNacimiento().isAfter(LocalDate.now().minusYears(18))) {
                result.rejectValue("fechaNacimiento", "edad.minima", "Debes tener al menos 18 años.");
            }

            if (result.hasErrors()) {
                model.addAttribute("postulante", postulante);
                return "postulante/mi-perfil-postulante";
            }

            clienteEnBD.setNombreCompleto(postulante.getNombreCompleto());
            clienteEnBD.setCedula(postulante.getCedula());
            clienteEnBD.setFechaNacimiento(postulante.getFechaNacimiento());
            clienteEnBD.setDepartamentoResidencia(postulante.getDepartamentoResidencia());

            if (postulante.getClaveUsu() != null && !postulante.getClaveUsu().isEmpty() && !contrasenaFalsa.equals(postulante.getClaveUsu())) {

                if (postulante.getRepclaveUsu() == null || !postulante.getClaveUsu().equals(postulante.getRepclaveUsu())) {
                    throw new Exception("Las contraseñas no coinciden.");
                }

                clienteEnBD.setClaveUsu(passwordEncoder.encode(postulante.getClaveUsu()));
            }

            if (fotoFile != null && !fotoFile.isEmpty()) {
                clienteEnBD.setNombreFoto(guardarArchivo(fotoFile, obtenerExtension(fotoFile.getOriginalFilename())));
            }

            if (cvFile != null && !cvFile.isEmpty()) {
                clienteEnBD.setNombreCv(guardarArchivo(cvFile, ".pdf"));
            }

            servicioPostulante.modificar(clienteEnBD);
            attributes.addFlashAttribute("mensajeModificar", "Postulante actualizado con éxito.");

            return "redirect:/postulante/informacion-postulante";

        } catch (Exception e) {
            model.addAttribute("postulante", postulante);
            model.addAttribute("mensajeModificar", "¡ERROR! " + e.getMessage());
            return "postulante/mi-perfil-postulante";
        }
    }

    @PostMapping("/eliminar")
    public String procesarEliminar(HttpServletRequest request, HttpServletResponse response, Model model, RedirectAttributes attributes) {

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
                throw new ExcepcionNoExiste("Debes ingresar a tu cuenta para eliminarla.");
            }

            servicioPostulante.eliminar(authentication.getName());
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            attributes.addFlashAttribute("mensaje", "Tu cuenta ha sido eliminada exitosamente.");

            return "redirect:/";

        } catch (ExcepcionNoExiste e) {
            model.addAttribute("mensaje", "¡ERROR! " + e.getMessage());
            return "postulante/mi-perfil-postulante";

        } catch (Exception e) {
            model.addAttribute("mensaje", "¡ERROR! " + e.getMessage());
            return "postulante/mi-perfil-postulante";
        }
    }
}