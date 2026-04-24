package com.smartcampus.exception;

import com.smartcampus.model.ErrorResponse;

import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        int statusCode = 422;
        ErrorResponse error = ErrorResponse.of(
                statusCode,
                "Unprocessable Entity",
                exception.getMessage(),
                uriInfo == null ? "" : uriInfo.getPath()
        );
        return Response.status(statusCode).entity(error).build();
    }
}
