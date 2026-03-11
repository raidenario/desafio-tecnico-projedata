package com.projedata.resource;

import com.projedata.dto.ProductDTO;
import com.projedata.dto.ProductRawMaterialDTO;
import com.projedata.service.ProductService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    @Inject
    ProductService productService;

    @GET
    public List<ProductDTO.Response> listAll() {
        return productService.listAll();
    }

    @GET
    @Path("/{id}")
    public ProductDTO.Response findById(@PathParam("id") Long id) {
        return productService.findById(id);
    }

    @POST
    public Response create(@Valid ProductDTO.CreateRequest request) {
        ProductDTO.Response created = productService.create(request);
        return Response.created(URI.create("/api/products/" + created.id))
                .entity(created)
                .build();
    }

    @PUT
    @Path("/{id}")
    public ProductDTO.Response update(@PathParam("id") Long id, @Valid ProductDTO.UpdateRequest request) {
        return productService.update(id, request);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        productService.delete(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/{productId}/raw-materials")
    public List<ProductDTO.RawMaterialAssociation> listRawMaterials(@PathParam("productId") Long productId) {
        return productService.listRawMaterials(productId);
    }

    @POST
    @Path("/{productId}/raw-materials")
    public Response addRawMaterial(@PathParam("productId") Long productId,
                                   @Valid ProductRawMaterialDTO.AddRequest request) {
        ProductRawMaterialDTO.Response response = productService.addRawMaterial(productId, request);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @PUT
    @Path("/{productId}/raw-materials/{associationId}")
    public ProductRawMaterialDTO.Response updateRawMaterialAssociation(
            @PathParam("productId") Long productId,
            @PathParam("associationId") Long associationId,
            @Valid ProductRawMaterialDTO.UpdateRequest request) {
        return productService.updateRawMaterialAssociation(productId, associationId, request);
    }

    @DELETE
    @Path("/{productId}/raw-materials/{associationId}")
    public Response removeRawMaterial(@PathParam("productId") Long productId,
                                      @PathParam("associationId") Long associationId) {
        productService.removeRawMaterial(productId, associationId);
        return Response.noContent().build();
    }
}
