
package com.example.keycloakclient.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class KeycloakAdminAuthService {

    @Value("${keycloak.admin.token-url}")
    private String tokenUrl; // e.g., http://localhost:8080/realms/master/protocol/openid-connect/token

    @Value("${keycloak.admin.username}")
    private String adminUser;

    @Value("${keycloak.admin.password}")
    private String adminPass;

    private final RestTemplate rest = new RestTemplate();

    public String getAdminAccessToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String,String> form = new LinkedMultiValueMap<>();
        form.add("client_id", "admin-cli");
        form.add("username", adminUser);
        form.add("password", adminPass);
        form.add("grant_type", "password");

        ResponseEntity<Map> resp = rest.postForEntity(tokenUrl, new HttpEntity<>(form, headers), Map.class);
        if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
            Object t = resp.getBody().get("access_token");
            if (t != null) return t.toString();
        }
        throw new IllegalStateException("Failed to obtain admin token: " + resp.getStatusCode());
    }
}
