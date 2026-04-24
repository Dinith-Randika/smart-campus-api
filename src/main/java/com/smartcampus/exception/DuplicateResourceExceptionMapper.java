package com.smartcampus.exception;

import com.smartcampus.model.ErrorResponse;

import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class DuplicateResourceExceptionMapper implements ExceptionMapper<DuplicateResourceException> {

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(DuplicateResourceException exception) {
        ErrorResponse error = ErrorResponse.of(
                Response.Status.CONFLICT.getStatusCode(),
                Response.Status.CONFLICT.getReasonPhrase(),
                exception.getMessage(),
                uriInfo == null ? "" : uriInfo.getPath()
        );
        return Response.status(Response.Status.CONFLICT).entity(error).build();
    }
}
