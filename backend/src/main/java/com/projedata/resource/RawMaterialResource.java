package com.projedata.resource;

import com.projedata.dto.RawMaterialDTO;
import com.projedata.service.RawMaterialService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/api/raw-materials")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RawMaterialResource {

    @Inject
    RawMaterialService rawMaterialService;

    @GET
    public List<RawMaterialDTO.Response> listAll() {
        return rawMaterialService.listAll();
    }

    @GET
    @Path("/{id}")
    public RawMaterialDTO.Response findById(@PathParam("id") Long id) {
        return rawMaterialService.findById(id);
    }

    @POST
    public Response create(@Valid RawMaterialDTO.CreateRequest request) {
        RawMaterialDTO.Response created = rawMaterialService.create(request);
        return Response.created(URI.create("/api/raw-materials/" + created.id))
                .entity(created)
                .build();
    }

    @PUT
    @Path("/{id}")
    public RawMaterialDTO.Response update(@PathParam("id") Long id, @Valid RawMaterialDTO.UpdateRequest request) {
        return rawMaterialService.update(id, request);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        rawMaterialService.delete(id);
        return Response.noContent().build();
    }
}
