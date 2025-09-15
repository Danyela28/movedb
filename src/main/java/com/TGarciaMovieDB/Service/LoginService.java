
package com.TGarciaMovieDB.Service;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;


@Service
public class LoginService {
    
    private final String apiKey = "a3b897398dcd8a40fa323609ad38f3d1";
    private final String baseUrl = "https://api.themoviedb.org/3";
    private final RestTemplate restTemplate = new RestTemplate();

    
    private String currentSessionId;

    //Request_token
    public ResponseEntity<String> generarRequestToken() {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + "/authentication/token/new")
                .queryParam("api_key", apiKey)
                .toUriString();
        
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        return new ResponseEntity<>(response.getBody(), HttpStatus.OK);
    }

    //Validacion y creacion de sesion
    public ResponseEntity<String> validarTokenConLogin(String username, String password, String requestToken) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + "/authentication/token/validate_with_login")
                .queryParam("api_key", apiKey)
                .toUriString();

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);
        body.put("request_token", requestToken);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

        // exitoso entra asesion
        if (response.getStatusCode() == HttpStatus.OK) {
            ResponseEntity<String> sessionResponse = crearSesion(requestToken);
            return sessionResponse;
        } else {
            // Regresamos el error 
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
        }
    }

    //crear sesion
    public ResponseEntity<String> crearSesion(String requestToken) {
        String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + "/authentication/session/new")
                .queryParam("api_key", apiKey)
                .toUriString();

        Map<String, String> body = new HashMap<>();
        body.put("request_token", requestToken);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            // Guardamos el session_id
            currentSessionId = (String) response.getBody().get("session_id");
        }

        return new ResponseEntity<>(response.getBody().toString(), response.getStatusCode());
    }

    //verificar si hay sesion
    public boolean existeSesion() {
        return currentSessionId != null && !currentSessionId.isEmpty();
    }

    public String getCurrentSessionId() {
        return currentSessionId;
    }
}
    

