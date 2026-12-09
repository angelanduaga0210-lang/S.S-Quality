package com.example.backend.controller;

import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api")
public class TestController {

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/user")
    public ResponseEntity<Map<String, String>> userEndpoint() {
        return ResponseEntity.ok(Map.of("message", "Acceso concedido: Bienvenido al recurso protegido de USUARIO (ROLE_USER)."));
    }

    @GetMapping("/admin")
    public ResponseEntity<Map<String, String>> adminEndpoint() {
        return ResponseEntity.ok(Map.of("message", "Acceso concedido: Bienvenido al panel exclusivo de ADMINISTRADOR (ROLE_ADMIN)."));
    }

    @GetMapping("/datos-cliente")
    public ResponseEntity<List<Map<String, Object>>> datosClienteEndpoint(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        Map<String, Object> claims = jwt.getClaims();

        String usuario = (String) claims.get("preferred_username");
        if (usuario == null) {
            usuario = jwt.getSubject();
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        List<Map<String, Object>> resultList = new ArrayList<>();

        if (isAdmin) {
            try {
                // 1. Authenticate against Keycloak admin-cli in master realm to get admin token
                String tokenUrl = "http://localhost:8080/realms/master/protocol/openid-connect/token";
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

                String body = "client_id=admin-cli&username=admin&password=admin&grant_type=password";
                HttpEntity<String> request = new HttpEntity<>(body, headers);

                ResponseEntity<Map> tokenResponse = restTemplate.postForEntity(tokenUrl, request, Map.class);
                if (tokenResponse.getBody() != null && tokenResponse.getBody().containsKey("access_token")) {
                    String adminAccessToken = (String) tokenResponse.getBody().get("access_token");

                    // 2. Fetch all users from POC-REALM
                    String usersUrl = "http://localhost:8080/admin/realms/poc-realm/users";
                    HttpHeaders authHeaders = new HttpHeaders();
                    authHeaders.setBearerAuth(adminAccessToken);
                    HttpEntity<Void> usersRequest = new HttpEntity<>(authHeaders);

                    ResponseEntity<List> usersResponse = restTemplate.exchange(usersUrl, HttpMethod.GET, usersRequest, List.class);
                    if (usersResponse.getBody() != null) {
                        List<Map<String, Object>> users = usersResponse.getBody();
                        for (Map<String, Object> u : users) {
                            Map<String, Object> uMap = new HashMap<>();
                            String username = (String) u.get("username");
                            uMap.put("usuario", username);

                            Map<String, List<String>> attributes = (Map<String, List<String>>) u.get("attributes");
                            if (attributes == null) {
                                attributes = new HashMap<>();
                            }

                            uMap.put("telefono", getAttributeValue(attributes, "telefono", "5512345678"));
                            uMap.put("numero_empleado", getAttributeValue(attributes, "numero_empleado", "EMP-102"));
                            uMap.put("saldo", getAttributeValue(attributes, "saldo", "$45,200.00"));
                            uMap.put("numero_cuenta", getAttributeValue(attributes, "numero_cuenta", "4152-3100-9876"));
                            uMap.put("rfc", getAttributeValue(attributes, "rfc", "AOGA981002XX1"));

                            resultList.add(uMap);
                        }
                    }
                }
            } catch (Exception e) {
                // Fallback if admin call fails
                Map<String, Object> fallback = new HashMap<>();
                fallback.put("usuario", usuario);
                fallback.put("telefono", (String) claims.getOrDefault("telefono", "5500000001"));
                fallback.put("numero_empleado", (String) claims.getOrDefault("numero_empleado", "EMP-001"));
                fallback.put("saldo", (String) claims.getOrDefault("saldo", "$120,000.00"));
                fallback.put("numero_cuenta", (String) claims.getOrDefault("numero_cuenta", "4152-0000-0001"));
                fallback.put("rfc", (String) claims.getOrDefault("rfc", "ADMI900101XX1"));
                resultList.add(fallback);
            }
        } else {
            // ROLE_USER: single item, only usuario, telefono, numero_empleado
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("usuario", usuario);
            userMap.put("telefono", claims.getOrDefault("telefono", "5512345678"));
            userMap.put("numero_empleado", claims.getOrDefault("numero_empleado", "EMP-102"));
            resultList.add(userMap);
        }

        return ResponseEntity.ok(resultList);
    }

    private String getAttributeValue(Map<String, List<String>> attributes, String key, String defaultValue) {
        if (attributes.containsKey(key) && attributes.get(key) != null && !attributes.get(key).isEmpty()) {
            return attributes.get(key).get(0);
        }
        return defaultValue;
    }
}

