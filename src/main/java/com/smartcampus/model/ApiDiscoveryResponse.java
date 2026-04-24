package com.smartcampus.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class ApiDiscoveryResponse {
    private String apiName;
    private String version;
    private String contactName;
    private String contactEmail;
    private Map<String, String> resources = new LinkedHashMap<>();

    public ApiDiscoveryResponse() {
    }

    public ApiDiscoveryResponse(String apiName, String version, String contactName, String contactEmail, Map<String, String> resources) {
        this.apiName = apiName;
        this.version = version;
        this.contactName = contactName;
        this.contactEmail = contactEmail;
        this.resources = resources;
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public Map<String, String> getResources() {
        return resources;
    }

    public void setResources(Map<String, String> resources) {
        this.resources = resources;
    }
}
