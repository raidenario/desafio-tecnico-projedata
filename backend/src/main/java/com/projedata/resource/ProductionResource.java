package com.projedata.resource;

import com.projedata.dto.ProductionSuggestionDTO;
import com.projedata.service.ProductionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/api/production")
@Produces(MediaType.APPLICATION_JSON)
public class ProductionResource {

    @Inject
    ProductionService productionService;

    @GET
    @Path("/suggestions")
    public ProductionSuggestionDTO.Response getSuggestions() {
        return productionService.calculateProductionSuggestions();
    }
}
