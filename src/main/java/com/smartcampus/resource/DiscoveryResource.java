package com.smartcampus.resource;

import com.smartcampus.model.ApiDiscoveryResponse;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.LinkedHashMap;
import java.util.Map;

@Path("")
@Produces(MediaType.APPLICATION_JSON)
public class DiscoveryResource {

    @GET
    public ApiDiscoveryResponse getDiscovery() {
        Map<String, String> resources = new LinkedHashMap<>();
        resources.put("rooms", "/api/v1/rooms");
        resources.put("sensors", "/api/v1/sensors");
        resources.put("sensorReadingsPattern", "/api/v1/sensors/{sensorId}/readings");
        resources.put("debugCrashDemo", "/api/v1/debug/boom");

        return new ApiDiscoveryResponse(
                "Smart Campus Sensor & Room Management API",
                "v1",
                "Campus Facilities API Team",
                "facilities-api@westminster.example",
                resources
        );
    }
}
