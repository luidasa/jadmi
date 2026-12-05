package mx.admino.controllers;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

	@GetMapping("/")
	public String index(Principal principal) {
		// Con sesión iniciada no se vuelve a mostrar el formulario de login.
		if (principal != null) {
			return "redirect:/condominios";
		}
		return "home";
	}
}
