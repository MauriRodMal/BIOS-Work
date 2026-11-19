package uy.edu.bios.ejemplos.bios_work.Configuracion;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.SimpleUrlLogoutSuccessHandler;

import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;

@Configuration
@EnableWebSecurity
public class Configuracionseguridad {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/",
                    "/inicio/**",
                    "/error",
                    "/error/**",
                    "/login",
                    "/css/**",
                    "/js/**",
                    "/img/**",
                    "/imagenes/**",
                    "/postulante/registrarpostulante"
                ).permitAll()

                .requestMatchers("/postulante/subidos/**").hasAnyAuthority("Cliente", "Postulante")
                .requestMatchers("/cliente/postulantes").hasAuthority("Cliente")

                .requestMatchers(
                    "/area/**",
                    "/consultor/**",
                    "/cliente/**"
                ).hasAuthority("Consultor")

                .requestMatchers(
                    "/ofertatrabajo/agregar",
                    "/ofertatrabajo/modificar",
                    "/ofertatrabajo/eliminar",
                    "/ofertatrabajo/confirmaEliminar/**",
                    "/ofertatrabajo/buscar",
                    "/ofertatrabajo/listar",
                    "/postulante/detalle/**"
                ).hasAuthority("Cliente")

                .requestMatchers(
                    "/postulante/informacion-postulante",
                    "/postulante/eliminar",
                    "/postulaciones/**"
                ).hasAuthority("Postulante")
                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .failureUrl("/login?error")
                .permitAll()
                .successHandler(new SimpleUrlAuthenticationSuccessHandler() {

                    @Override
                    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

                        FlashMap flashMap = new FlashMap();
                        flashMap.put("mensaje", "Has ingresado a tu cuenta.");

                        new SessionFlashMapManager().saveOutputFlashMap(flashMap, request, response);

                        String rol = authentication.getAuthorities().iterator().next().getAuthority();

                        if (rol.equals("Consultor")) {
                            setDefaultTargetUrl("/consultor/listar");
                        } else if (rol.equals("Cliente")) {
                            setDefaultTargetUrl("/ofertatrabajo/listar");
                        } else if (rol.equals("Postulante")) {
                            setDefaultTargetUrl("/postulaciones/listar-ofertas");
                        } else {
                            setDefaultTargetUrl("/");
                        }
                        super.onAuthenticationSuccess(request, response, authentication);
                    }
                })
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .permitAll()
                .logoutSuccessHandler(new SimpleUrlLogoutSuccessHandler() {

                    @Override
                    public void onLogoutSuccess( HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

                        FlashMap flashMap = new FlashMap();
                        flashMap.put("mensaje", "Has salido de tu cuenta.");

                        new SessionFlashMapManager().saveOutputFlashMap(flashMap, request, response);
                        setDefaultTargetUrl("/");
                        super.onLogoutSuccess(request, response, authentication);
                    }
                })
            )
            .exceptionHandling(ex -> ex.accessDeniedPage("/error/403"));
            
        return http.build();
    }
}