package com.sentinel.keystore_sentinel.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sap.integration")
public class SapIntegrationProperties {

    private boolean enabled;
    private final OAuth oauth = new OAuth();
    private final Keystore keystore = new Keystore();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public OAuth getOauth() {
        return oauth;
    }

    public Keystore getKeystore() {
        return keystore;
    }

    public static class OAuth {
        private String clientId;
        private String clientSecret;
        private String tokenUrl;
        private String tenantUrl;

        public String getClientId() {
            return clientId;
        }

        public void setClientId(String clientId) {
            this.clientId = clientId;
        }

        public String getClientSecret() {
            return clientSecret;
        }

        public void setClientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
        }

        public String getTokenUrl() {
            return tokenUrl;
        }

        public void setTokenUrl(String tokenUrl) {
            this.tokenUrl = tokenUrl;
        }

        public String getTenantUrl() {
            return tenantUrl;
        }

        public void setTenantUrl(String tenantUrl) {
            this.tenantUrl = tenantUrl;
        }
    }

    public static class Keystore {
        private String resourcePath = "/api/v1/KeystoreEntries";

        public String getResourcePath() {
            return resourcePath;
        }

        public void setResourcePath(String resourcePath) {
            this.resourcePath = resourcePath;
        }
    }
}