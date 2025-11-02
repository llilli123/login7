package com.ejemplo2.login7.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Se encarga de manejar las rutas (endpoints HTTP) y devolver vistas
@Controller
public class AuthController {

    @GetMapping("/")
  public String home(Model model, Authentication auth) {
    model.addAttribute("username", auth.getName());
    return "home"; // protegido: USER o ADMIN

        // Model: objeto para pasar datos a la vista (home.html).
        // Authentication: contiene la info del usuario logueado.
  }

  @GetMapping("/admin")
  public String admin(Model model, Authentication auth) {
    model.addAttribute("username", auth.getName());
    return "admin"; // requiere ROLE_ADMIN
  }

  @GetMapping("/h2-console")
  public String h2(Model model, Authentication auth) {
    model.addAttribute("username", auth.getName());
    return "admin"; // requiere ROLE_ADMIN
  }

  @GetMapping("/login")
  public String login() {
    return "login"; // público
  }

}
