package edu.csc3374.translator;

import edu.csc3374.translator.model.TranslationRequest;
import edu.csc3374.translator.model.TranslationResponse;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class TranslatorResource {
    private final TranslationService translationService = new TranslationService();

    @GET
    @Path("health")
    public String health() {
        return "{\"status\":\"UP\"}";
    }

    @POST
    @Path("api/translate")
    @Consumes(MediaType.APPLICATION_JSON)
    public TranslationResponse translate(TranslationRequest request) {
        return translationService.translate(request);
    }
}
