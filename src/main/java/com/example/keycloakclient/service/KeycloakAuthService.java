
package com.example.keycloakclient.service;

import com.example.keycloakclient.dto.AuthRequest;
import com.example.keycloakclient.dto.TokenResponse;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.text.ParseException;
import java.util.*;

@Service
public class KeycloakAuthService {

    @Value("${keycloak.token-url}")
    private String tokenUrl;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> authenticate(String realm, AuthRequest request) throws ParseException {
        String url = tokenUrl.replace("{realm}", realm);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        Map<String, String> params = new LinkedHashMap<>();
        params.put("grant_type", "password");
        params.put("client_id", clientId);
        if (clientSecret != null && !clientSecret.isBlank()) {
            params.put("client_secret", clientSecret);
        }
        params.put("username", request.getUsername());
        params.put("password", request.getPassword());

        StringBuilder body = new StringBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (body.length() > 0) body.append("&");
            body.append(e.getKey()).append("=").append(e.getValue());
        }

        HttpEntity<String> entity = new HttpEntity<>(body.toString(), headers);
        ResponseEntity<TokenResponse> response = restTemplate.exchange(url, HttpMethod.POST, entity, TokenResponse.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            String token = response.getBody().getAccessToken();
            SignedJWT jwt = SignedJWT.parse(token);
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            return claims.getClaims();
        }
        throw new RuntimeException("Authentication failed: " + response.getStatusCode());
    }
}
