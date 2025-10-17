
package com.example.keycloakclient.service;

import com.example.keycloakclient.dto.TenantProvisionRequest;
import com.example.keycloakclient.dto.TenantProvisionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KeycloakProvisionService {

    @Value("${keycloak.base-url}")
    private String baseUrl; // http://localhost:8080

    private final KeycloakAdminAuthService adminAuth;
    private final RestTemplate rest = new RestTemplate();

    public KeycloakProvisionService(KeycloakAdminAuthService adminAuth) {
        this.adminAuth = adminAuth;
    }

    public TenantProvisionResponse provision(TenantProvisionRequest req) {
        String token = adminAuth.getAdminAccessToken();
        createRealm(token, req.getRealmName());
        String clientUuid = createClient(token, req);
        String secret = req.isConfidential() ? getClientSecret(token, req.getRealmName(), clientUuid) : null;
        TenantProvisionResponse out = new TenantProvisionResponse();
        out.setRealmName(req.getRealmName());
        out.setClientId(req.getClientId());
        out.setClientUuid(clientUuid);
        out.setClientSecret(secret);
        return out;
    }

    public void addUserAttributeMapper(String token, String realm, String clientUuid, String userAttr, String claimName) {
        String url = baseUrl + "/admin/realms/" + realm + "/clients/" + clientUuid + "/protocol-mappers/models";
        Map<String,Object> mapper = new HashMap<>();
        mapper.put("name", "Auto " + claimName);
        mapper.put("protocol", "openid-connect");
        mapper.put("protocolMapper", "oidc-usermodel-attribute-mapper");
        Map<String,String> cfg = new HashMap<>();
        cfg.put("user.attribute", userAttr);
        cfg.put("claim.name", claimName);
        cfg.put("jsonType.label", "JSON");
        cfg.put("multivalued", "true");
        cfg.put("access.token.claim", "true");
        cfg.put("id.token.claim", "true");
        cfg.put("userinfo.token.claim", "true");
        mapper.put("config", cfg);
        HttpHeaders h = authHeaders(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        rest.exchange(url, HttpMethod.POST, new HttpEntity<>(mapper, h), String.class);
    }

    private void createRealm(String token, String realmName) {
        String url = baseUrl + "/admin/realms";
        HttpHeaders h = authHeaders(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        Map<String,Object> realm = Map.of("realm", realmName, "enabled", true);
        ResponseEntity<String> resp = rest.exchange(url, HttpMethod.POST, new HttpEntity<>(realm, h), String.class);
        if (!resp.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("Realm create failed: " + resp.getStatusCode());
        }
    }

    private String createClient(String token, TenantProvisionRequest req) {
        String url = baseUrl + "/admin/realms/" + req.getRealmName() + "/clients";
        HttpHeaders h = authHeaders(token);
        h.setContentType(MediaType.APPLICATION_JSON);

        Map<String,Object> client = new HashMap<>();
        client.put("clientId", req.getClientId());
        client.put("enabled", true);
        client.put("protocol", "openid-connect");
        if (req.getRedirectUris() != null && !req.getRedirectUris().isEmpty()) {
            client.put("redirectUris", req.getRedirectUris());
        }
        if (req.isConfidential()) {
            client.put("publicClient", false);
            client.put("clientAuthenticatorType", "client-secret");
            client.put("serviceAccountsEnabled", true);
        } else {
            client.put("publicClient", true);
        }
        client.put("directAccessGrantsEnabled", req.isDirectAccessGrantsEnabled());

        ResponseEntity<String> resp = rest.exchange(url, HttpMethod.POST, new HttpEntity<>(client, h), String.class);
        if (!resp.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("Client create failed: " + resp.getStatusCode());
        }

        // Get internal UUID
        String listUrl = baseUrl + "/admin/realms/" + req.getRealmName() + "/clients?clientId=" + req.getClientId();
        ResponseEntity<List> listResp = rest.exchange(listUrl, HttpMethod.GET, new HttpEntity<>(h), List.class);
        List<Map<String,Object>> list = (List<Map<String,Object>>) listResp.getBody();
        if (list == null || list.isEmpty()) throw new IllegalStateException("Client not found after creation");
        return String.valueOf(list.get(0).get("id"));
    }

    private String getClientSecret(String token, String realmName, String clientUuid) {
        String url = baseUrl + "/admin/realms/" + realmName + "/clients/" + clientUuid + "/client-secret";
        ResponseEntity<Map> resp = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(authHeaders(token)), Map.class);
        Map<?,?> body = resp.getBody();
        return body != null ? String.valueOf(body.get("value")) : null;
    }

    private HttpHeaders authHeaders(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        return h;
    }
}
