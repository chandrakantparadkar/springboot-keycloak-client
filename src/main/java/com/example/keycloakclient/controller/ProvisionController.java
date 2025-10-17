
package com.example.keycloakclient.controller;

import com.example.keycloakclient.dto.TenantProvisionRequest;
import com.example.keycloakclient.dto.TenantProvisionResponse;
import com.example.keycloakclient.service.KeycloakAdminAuthService;
import com.example.keycloakclient.service.KeycloakProvisionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/provision")
public class ProvisionController {

    private final KeycloakProvisionService provisionService;
    private final KeycloakAdminAuthService adminAuthService;

    public ProvisionController(KeycloakProvisionService provisionService, KeycloakAdminAuthService adminAuthService) {
        this.provisionService = provisionService;
        this.adminAuthService = adminAuthService;
    }

    @PostMapping("/tenants")
    public ResponseEntity<TenantProvisionResponse> createTenant(@Valid @RequestBody TenantProvisionRequest req) {
        TenantProvisionResponse out = provisionService.provision(req);
        return ResponseEntity.ok(out);
    }

    /** Optional: auto-create user-attribute mappers after client creation */
    @PostMapping("/tenants/{realm}/clients/{clientUuid}/mappers")
    public ResponseEntity<Void> addDefaultMappers(@PathVariable String realm,
                                                  @PathVariable String clientUuid) {
        String token = adminAuthService.getAdminAccessToken();
        provisionService.addUserAttributeMapper(token, realm, clientUuid, "external.roles", "db_roles");
        provisionService.addUserAttributeMapper(token, realm, clientUuid, "external.groups", "db_groups");
        provisionService.addUserAttributeMapper(token, realm, clientUuid, "external.permissions", "db_permissions");
        return ResponseEntity.ok().build();
    }
}
