package uy.edu.bios.ejemplos.bios_work.servicios;
import java.util.HashSet;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import uy.edu.bios.ejemplos.bios_work.entidades.Usuarios;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioCliente;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioConsultor;
import uy.edu.bios.ejemplos.bios_work.repositorios.IRepositorioPostulante;

@Service
public class Serviciousuario implements UserDetailsService {

    @Autowired
    private IRepositorioCliente repositorioCliente;

    @Autowired
    private IRepositorioConsultor repositorioConsultor;

    @Autowired
    private IRepositorioPostulante repositorioPostulante;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Usuarios usuario = repositorioCliente.findById(username).orElse(null);

        if (usuario == null) {
            usuario = repositorioConsultor.findById(username).orElse(null);
        }

        if (usuario == null) {
            usuario = repositorioPostulante.findById(username).orElse(null);
        }

        if (usuario == null || !usuario.isActivo()) {
            throw new UsernameNotFoundException("El usuario no existe.");
        }

        Set<GrantedAuthority> roles = new HashSet<>();

        roles.add(new SimpleGrantedAuthority(usuario.getRol().getRol()));

        return new User(usuario.getNombreUsu(), usuario.getClaveUsu(), usuario.isActivo(), true, true, true, roles);
    }
}
