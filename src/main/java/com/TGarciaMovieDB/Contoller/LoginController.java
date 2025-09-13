
package com.TGarciaMovieDB.Contoller;

import ch.qos.logback.core.model.Model;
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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

@Controller
@RequestMapping("moviedb")
public class LoginController {
    
    @Value("${api.base-url}")
    private String apiBaseUrl;
    
    @Value("${api.key}")
    private String ApiKey;
    
    //Retornar la vista
   @GetMapping
   public String Login(Model model) {

        return "Login";
   }
   @GetMapping("/token")
   @ResponseBody
   public ResponseEntity<?>createRequestToken(HttpSession session){
       try{
           String url = apiBaseUrl + "/auth/token";  
           HttpHeaders headers = new HttpHeaders();
           headers.setContentType(MediaType.APPLICATION_JSON);
           
           HttpEntity<String>request = new HttpEntity<>(headers);
           
           RestTemplate restTemplate = new RestTemplate();
           HttpEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);
           if(response.getStatusCode().is2xxSuccessful() && response.getBody() != null){
               Map<String, Object>responseBody = response.getBody();
               
               boolean success=(Boolean) responseBody.get("success");
               String requestToken = (String) responseBody.get("request_token");
               String expiresAt = (String) responseBody.get("expires_at");
               
               if(success){
                   session.setAttribute("request_token", requestToken);
                   session.setAttribute("token_expires", expiresAt);
                   
                   Map<String, Object> responseData = new HashMap<>();
                   responseData.put("success", true);
                   responseData.put("expires_at", expiresAt);
                   responseData.put("request_token", requestToken);
                   
                   return ResponseEntity.ok(responseData);
               }
               
           }
           return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "message", "Error al crear request token"));
       }catch(Exception ex){
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Error interno",
                   "error", ex.getMessage()));
       }
       
   }
//    
//    @PostMapping
    
    
}
