package com.smartcampus.resource;

import com.smartcampus.repository.CampusRepository;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/debug")
@Produces(MediaType.APPLICATION_JSON)
public class DebugResource {

    private final CampusRepository repository = CampusRepository.getInstance();

    @GET
    @Path("/boom")
    public void triggerCrash() {
        repository.triggerUnexpectedFailure();
    }
}
