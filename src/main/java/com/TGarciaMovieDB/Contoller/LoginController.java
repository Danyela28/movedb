
package com.TGarciaMovieDB.Contoller;

import ch.qos.logback.core.model.Model;
import com.TGarciaMovieDB.Service.LoginService;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

@Controller
@RequestMapping("/auth")
public class LoginController {
    
    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    //Obtener request_token
    @GetMapping("/request-token")
    @ResponseBody
    public ResponseEntity<String> generarRequestToken() {
        return loginService.generarRequestToken();
    }

    //Validar token con login y crear sesión
    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<String> login(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String requestToken) {
        return loginService.validarTokenConLogin(username, password, requestToken);
    }

    // acceso a otra vista protegida
    @GetMapping("/moviedb")
    public String accedermoviedb() {
        if (loginService.existeSesion()) {
            return "moviedb";
        } else {
            return "redirect:/auth/login-view"; // Redirige a la vista de login
        }
    }

    // Vista de login 
    @GetMapping("/login-view")
    public String LoginV() {
        return "login"; 
    }
    
    
}
