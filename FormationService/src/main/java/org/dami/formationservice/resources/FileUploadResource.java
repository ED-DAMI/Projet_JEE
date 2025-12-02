package org.dami.formationservice.resources;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.media.multipart.FormDataBodyPart;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
@Path("/api/file")
public class FileUploadResource {

    @Value("${server.port}")
    private String serverPort;

    private final String UPLOAD_DIR = "uploads";

    private static final List<String> ALLOWED_IMAGE_MIMES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp"
    );

    private static final List<String> ALLOWED_VIDEO_MIMES = Arrays.asList(
            "video/mp4", "video/webm", "video/ogg", "video/quicktime"
    );

    private static final List<String> ALLOWED_FILE_MIMES;
    static {
        ALLOWED_FILE_MIMES = Arrays.asList(
                "image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp",
                "video/mp4", "video/webm", "video/ogg", "video/quicktime"
        );
    }

    @POST
    @Path("/upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadFile(
            @FormDataParam("file") InputStream fileInputStream,
            @FormDataParam("file") FormDataContentDisposition fileMetaData,
            @FormDataParam("file") FormDataBodyPart filePart
    ) {
        if (fileInputStream == null || fileMetaData == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Veuillez sélectionner un fichier à uploader.\"}")
                    .build();
        }

        String originalFileName = fileMetaData.getFileName();
        String contentType = filePart.getMediaType().toString(); // MIME réel

        if (!ALLOWED_FILE_MIMES.contains(contentType)) {
            return Response.status(Response.Status.UNSUPPORTED_MEDIA_TYPE)
                    .entity("{\"error\": \"Type de fichier non autorisé. Types acceptés: " + String.join(", ", ALLOWED_FILE_MIMES) + "\"}")
                    .build();
        }

        try {
            java.nio.file.Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileExtension = "";
            if (originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }

            String newFileName = UUID.randomUUID().toString() + fileExtension;
            java.nio.file.Path filePath = uploadPath.resolve(newFileName);

            // Copier le fichier
            Files.copy(fileInputStream, filePath, StandardCopyOption.REPLACE_EXISTING);

            // Déterminer le type du fichier
            String fileType;
            if (ALLOWED_IMAGE_MIMES.contains(contentType)) {
                fileType = "IMAGE";
            } else if (ALLOWED_VIDEO_MIMES.contains(contentType)) {
                fileType = "VIDEO";
            } else {
                fileType = "UNKNOWN";
            }

            String fileUrl = "http://localhost:" + serverPort + "/api/file/" + newFileName;

            String jsonResponse = String.format("{\"fileUrl\": \"%s\", \"fileType\": \"%s\"}", fileUrl, fileType);
            return Response.ok(jsonResponse).build();

        } catch (IOException e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Erreur lors de l'upload du fichier: " + e.getMessage() + "\"}")
                    .build();
        } finally {
            try {
                if (fileInputStream != null) fileInputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @GET
    @Path("{filename}")
    @Produces({"image/*", "video/*"})
    public Response getFile(@PathParam("filename") String filename) {
        System.out.println("filname:"+filename);
        try {
            java.nio.file.Path filePath = Paths.get(UPLOAD_DIR).resolve(filename).normalize();
            if (!Files.exists(filePath)) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Fichier non trouvé\"}")
                        .build();
            }

            String contentType = Files.probeContentType(filePath);
            byte[] fileBytes = Files.readAllBytes(filePath);

            return Response.ok(fileBytes, contentType).build();

        } catch (IOException e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

}
