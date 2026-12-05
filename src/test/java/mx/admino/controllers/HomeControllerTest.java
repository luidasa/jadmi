package mx.admino.controllers;

import mx.admino.WebSecurityConfig;
import mx.admino.services.CondominioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HomeController.class)
@Import(WebSecurityConfig.class)
class HomeControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    PasswordEncoder passwordEncoder;

    @MockBean
    UserDetailsService userDetailsService;

    @MockBean
    CondominioService condominioService;

    @Test
    void anonimoEnRaizVaAlLogin() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void despuesDelLoginLaRaizRedireccionaACondominios() throws Exception {
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(
                User.withUsername("admin").password(passwordEncoder.encode("secreto")).roles("ADMIN").build());

        // El usuario entra a "/" sin sesión y Spring Security lo manda al login.
        MockHttpSession session = new MockHttpSession();
        mvc.perform(get("/").session(session))
                .andExpect(status().is3xxRedirection());

        // Al iniciar sesión regresa a la petición guardada, "/".
        MvcResult login = mvc.perform(post("/login").param("username", "admin").param("password", "secreto").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/?continue"))
                .andReturn();
        MockHttpSession autenticada = (MockHttpSession) login.getRequest().getSession(false);

        // "/" ya no debe mostrar otra vez el formulario de login.
        mvc.perform(get("/").session(autenticada))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/condominios"));
    }
}
