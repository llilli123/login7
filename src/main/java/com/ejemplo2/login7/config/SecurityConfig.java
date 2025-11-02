package com.ejemplo2.login7.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.ejemplo2.login7.model.UserAccount;
import com.ejemplo2.login7.repo.UserAccountRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Marcamos este método con @Bean para que Spring lo registre en su "contenedor".
  // Así, cuando otra clase necesite un PasswordEncoder, Spring sabrá cuál entregar.
  @Bean
  PasswordEncoder passwordEncoder() {

    // Crea un PasswordEncoder que soporta múltiples algoritmos
    // (bcrypt, noop, pbkdf2, etc.), usando un prefijo en la contraseña.
    // Ejemplo: "{noop}1234" significa "no encriptado".
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }
  


  // Este @Bean define un servicio de usuarios personalizado.
  // Spring Security lo usará para cargar usuarios desde H2.
  @Bean
  UserDetailsService userDetailsService(UserAccountRepository repo) {
    // Este método recibe un "username" y debe devolver un UserDetails.
    return username -> {
      // Buscamos en la base de datos al usuario con ese username.
        // Si no existe, lanzamos UsernameNotFoundException (Spring lo entiende y
        // rechaza el login).

      UserAccount u = repo.findByUsername(username)
          .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
          // Los roles en la base de datos están guardados en un String, separados por comas.

      String[] roles = u.getRoles().split("\\s*,\\s*");
      return User.withUsername(u.getUsername())
          .password(u.getPassword()) // acepta {noop}xxx
          .roles(roles)              // Roles del usuario (ROLE_USER, ROLE_ADMIN)
          .disabled(!u.isEnabled())  // Si en la BD está marcado como "no habilitado"
          .build();                  // Creamos el objeto final
    };
  }

  // SecurityFilterChain: es la cadena de filtros de Spring Security.
  // Aquí definimos cómo se manejan las peticiones HTTP (qué está protegido, qué no, login, logout, etc.)
  @Bean
  SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
      // Configuración de CSRF (Cross Site Request Forgery).
      // CSRF protege contra ataques de falsificación de peticiones.
      // Aquí le decimos a Spring: "Ignora el CSRF para la ruta de la consola H2",
      // porque si no, el formulario de H2 no funcionaría.
      .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))

      // Configuración de cabeceras HTTP.
      // H2 necesita permisos especiales para poder abrir su consola en un frame
      // Aquí permitimos que los frames vengan del mismo URL)
      .headers(h -> h.frameOptions(f -> f.sameOrigin()))

       // Configuración de autorización de rutas.
      .authorizeHttpRequests(auth -> auth
        // Permitimos acceso libre (sin login) a:
        // - /login (la página de login)
        // - /h2-console/** (la consola de H2)
        // - /css/**, /js/**, /images/** (archivos estáticos como estilos, scripts, imágenes)
        .requestMatchers("/login", "/h2-console/**", "/css/**", "/js/**", "/images/**").permitAll()
        // Solo usuarios con rol ADMIN pueden entrar a rutas que empiezan con /admin
        .requestMatchers("/admin/**").hasRole("ADMIN")
        // Cualquier otra ruta necesita estar autenticada (usuario logueado).
        .anyRequest().authenticated()
      )

      // Configuración del formulario de login.
      .formLogin(f -> f
        // Página de login personalizada
        .loginPage("/login")
        // Si el login es exitoso, redirigir al home
        .defaultSuccessUrl("/", true)
         // Permitimos que cualquiera (aunque no esté logueado) pueda acceder a /login.
        .permitAll()
      )
      // Configuración de logout 
       // Al cerrar sesión, redirige al login con el parámetro ?logout.
        // Esto permite mostrar un mensaje tipo "Has cerrado sesión"
      .logout(l -> l.logoutSuccessUrl("/login?logout").permitAll());

    // Al final construimos la configuración y la devolvemos a Spring.
    return http.build();
  }

}
