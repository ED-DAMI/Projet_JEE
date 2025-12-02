package org.dami.formationservice.resources;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.dami.formationservice.entity.Formation;
import org.dami.formationservice.repository.FormationRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@Path("/api/formations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FormationController {

    private final FormationRepo formationRepo;

    public FormationController(FormationRepo formationRepo) {
        this.formationRepo = formationRepo;
    }

    @POST
    public Response createFormation(Formation formation) {

        if (formation == null || formation.getTitre() == null || formation.getTitre().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Le titre de la formation est obligatoire.")
                    .build();
        }

        formation.setDerniereMiseAJour(LocalDate.now());
        Formation saved = formationRepo.save(formation);

        return Response.status(Response.Status.CREATED).entity(saved).build();
    }

    @GET
    @Path("/{id}")
    public Response getFormation(@PathParam("id") long id) {
        Optional<Formation> optional = formationRepo.findById(id);
        return optional.map(formation -> Response.ok(formation).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity("Formation non trouvée")
                        .build());
    }

    @GET
    public Response getAllFormation() {
        List<Formation> formations = formationRepo.findAll();
        return Response.ok(formations).build();
    }


    @PUT
    @Path("/{id}")
    public Response updateFormation(@PathParam("id") long id, Formation newData) {

        Optional<Formation> optional = formationRepo.findById(id);
        if (optional.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Formation avec id " + id + " introuvable.")
                    .build();
        }

        Formation formation = optional.get();

        // Mise à jour des champs
        if (newData.getTitre() != null) formation.setTitre(newData.getTitre());

        formation.setDerniereMiseAJour(LocalDate.now());

        Formation updated = formationRepo.save(formation);

        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteFormation(@PathParam("id") long id) {
        Optional<Formation> optional = formationRepo.findById(id);

        if (optional.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Impossible de supprimer : Formation introuvable.")
                    .build();
        }

        formationRepo.deleteById(id);
        System.out.println(" formation supprimer avec success "+id);
        return Response
                .ok(HttpStatus.NO_CONTENT)
                .build();
    }
}
