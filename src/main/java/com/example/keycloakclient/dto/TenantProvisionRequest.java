
package com.example.keycloakclient.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class TenantProvisionRequest {
    @NotBlank private String realmName;
    @NotBlank private String clientId;
    private boolean confidential = true; // default confidential
    private boolean directAccessGrantsEnabled = true;
    private List<String> redirectUris;

    public String getRealmName() { return realmName; }
    public void setRealmName(String realmName) { this.realmName = realmName; }
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public boolean isConfidential() { return confidential; }
    public void setConfidential(boolean confidential) { this.confidential = confidential; }
    public boolean isDirectAccessGrantsEnabled() { return directAccessGrantsEnabled; }
    public void setDirectAccessGrantsEnabled(boolean val) { this.directAccessGrantsEnabled = val; }
    public List<String> getRedirectUris() { return redirectUris; }
    public void setRedirectUris(List<String> redirectUris) { this.redirectUris = redirectUris; }
}
