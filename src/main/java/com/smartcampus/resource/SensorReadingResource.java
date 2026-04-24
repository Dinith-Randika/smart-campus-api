package com.smartcampus.resource;

import com.smartcampus.model.SensorReading;
import com.smartcampus.repository.CampusRepository;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;

@Produces(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;
    private final CampusRepository repository;

    public SensorReadingResource(String sensorId, CampusRepository repository) {
        this.sensorId = sensorId;
        this.repository = repository;
    }

    @GET
    public List<SensorReading> getSensorReadings() {
        return repository.getSensorReadings(sensorId);
    }

    @GET
    @Path("/{readingId}")
    public SensorReading getReadingById(@PathParam("readingId") String readingId) {
        return repository.getSensorReadingById(sensorId, readingId);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addSensorReading(SensorReading reading, @Context UriInfo uriInfo) {
        SensorReading created = repository.addSensorReading(sensorId, reading);
        URI location = uriInfo.getAbsolutePathBuilder().path(created.getId()).build();
        return Response.created(location).entity(created).build();
    }
}
