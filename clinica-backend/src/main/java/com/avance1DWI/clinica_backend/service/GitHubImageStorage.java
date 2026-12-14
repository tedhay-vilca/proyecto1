package com.avance1DWI.clinica_backend.service;

import com.avance1DWI.clinica_backend.dto.ProductoResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class GitHubImageStorage {

    private static final String CATALOG_PATH = "clinica-frontend/public/product-catalog.json";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String token;
    private final String owner;
    private final String repository;
    private final String branch;
    private final String imagePath;

    public GitHubImageStorage(
            ObjectMapper objectMapper,
            @Value("${GITHUB_IMAGES_TOKEN:}") String token,
            @Value("${GITHUB_IMAGES_OWNER:tedhay-vilca}") String owner,
            @Value("${GITHUB_IMAGES_REPO:proyecto1}") String repository,
            @Value("${GITHUB_IMAGES_BRANCH:main}") String branch,
            @Value("${GITHUB_IMAGES_PATH:clinica-frontend/public/images/product-uploads}") String imagePath
    ) {
        this.restClient = RestClient.create("https://api.github.com");
        this.objectMapper = objectMapper;
        this.token = token;
        this.owner = owner;
        this.repository = repository;
        this.branch = branch;
        this.imagePath = imagePath.replaceAll("^/|/$", "");
    }

    public String upload(Long productId, String contentType, byte[] data) {
        if (token.isBlank()) {
            throw new GitHubImageStorageException(
                    "Falta configurar GITHUB_IMAGES_TOKEN en Render para guardar fotos en GitHub."
            );
        }

        String extension = switch (contentType) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            default -> throw new GitHubImageStorageException("El formato de la imagen no es válido.");
        };
        String path = imagePath + "/" + productId + "/" + UUID.randomUUID() + "." + extension;
        String encodedPath = encodePath(path);
        Map<String, Object> request = Map.of(
                "message", "Add product image " + productId,
                "branch", branch,
                "content", Base64.getEncoder().encodeToString(data)
        );

        try {
            restClient.put()
                    .uri("/repos/" + owner + "/" + repository + "/contents/" + encodedPath)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            throw new GitHubImageStorageException(
                    "GitHub no pudo guardar la foto (HTTP " + exception.getStatusCode().value() + "). "
                            + "Revisa el permiso de escritura del token.",
                    exception
            );
        } catch (RuntimeException exception) {
            throw new GitHubImageStorageException("No se pudo conectar con GitHub para guardar la foto.", exception);
        }

        return "https://raw.githubusercontent.com/" + owner + "/" + repository + "/" + branch + "/" + path;
    }

    public void saveProductCatalog(List<ProductoResponse> products) {
        if (token.isBlank()) {
            throw new GitHubImageStorageException(
                    "Falta configurar GITHUB_IMAGES_TOKEN en Render para actualizar el catálogo de GitHub."
            );
        }

        byte[] catalogJson;
        try {
            catalogJson = objectMapper.writeValueAsBytes(products);
        } catch (JacksonException exception) {
            throw new GitHubImageStorageException("No se pudo preparar el catálogo para guardarlo en GitHub.", exception);
        }

        String encodedPath = encodePath(CATALOG_PATH);
        String endpoint = "/repos/" + owner + "/" + repository + "/contents/" + encodedPath;
        String sha = findFileSha(endpoint);
        Map<String, Object> request = new HashMap<>();
        request.put("message", "Update product catalog");
        request.put("branch", branch);
        request.put("content", Base64.getEncoder().encodeToString(catalogJson));
        if (sha != null) request.put("sha", sha);

        try {
            restClient.put()
                    .uri(endpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            throw new GitHubImageStorageException(
                    "GitHub no pudo actualizar el catálogo (HTTP " + exception.getStatusCode().value()
                            + "). Revisa el permiso de escritura del token.",
                    exception
            );
        } catch (RuntimeException exception) {
            throw new GitHubImageStorageException("No se pudo conectar con GitHub para actualizar el catálogo.", exception);
        }
    }

    private String findFileSha(String endpoint) {
        try {
            Map<?, ?> file = restClient.get()
                    .uri(endpoint + "?ref=" + java.net.URLEncoder.encode(
                            branch, java.nio.charset.StandardCharsets.UTF_8
                    ).replace("+", "%20"))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .retrieve()
                    .body(Map.class);
            Object sha = file == null ? null : file.get("sha");
            if (sha instanceof String fileSha && !fileSha.isBlank()) return fileSha;
            throw new GitHubImageStorageException("GitHub no devolvió la versión del catálogo que se va a actualizar.");
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) return null;
            throw new GitHubImageStorageException(
                    "GitHub no pudo comprobar el catálogo antes de actualizarlo (HTTP "
                            + exception.getStatusCode().value() + ").",
                    exception
            );
        }
    }

    public void deleteIfManaged(String imageUrl) {
        String prefix = "https://raw.githubusercontent.com/" + owner + "/" + repository + "/" + branch + "/"
                + imagePath + "/";
        if (imageUrl == null || !imageUrl.startsWith(prefix)) return;
        if (token.isBlank()) {
            throw new GitHubImageStorageException(
                    "Falta configurar GITHUB_IMAGES_TOKEN en Render para eliminar fotos de GitHub."
            );
        }

        String path = imageUrl.substring(("https://raw.githubusercontent.com/" + owner + "/" + repository + "/"
                + branch + "/").length());
        if (!path.matches(java.util.regex.Pattern.quote(imagePath) + "/\\d+/[0-9a-f-]+\\.(jpg|png|webp)")) {
            throw new GitHubImageStorageException("La ruta de la foto en GitHub no es válida.");
        }

        String encodedPath = encodePath(path);
        String endpoint = "/repos/" + owner + "/" + repository + "/contents/" + encodedPath;
        Map<?, ?> contents;
        try {
            contents = restClient.get()
                    .uri(endpoint + "?ref=" + branch)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .retrieve()
                    .body(Map.class);
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) return;
            throw new GitHubImageStorageException(
                    "GitHub no pudo comprobar la foto antes de eliminarla (HTTP "
                            + exception.getStatusCode().value() + ").",
                    exception
            );
        }

        Object sha = contents == null ? null : contents.get("sha");
        if (!(sha instanceof String fileSha) || fileSha.isBlank()) {
            throw new GitHubImageStorageException("GitHub no devolvió la versión de la foto que se va a eliminar.");
        }

        try {
            restClient.method(org.springframework.http.HttpMethod.DELETE)
                    .uri(endpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .body(Map.of(
                            "message", "Delete product image",
                            "sha", fileSha,
                            "branch", branch
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            throw new GitHubImageStorageException(
                    "GitHub no pudo eliminar la foto (HTTP " + exception.getStatusCode().value() + ").",
                    exception
            );
        } catch (RuntimeException exception) {
            throw new GitHubImageStorageException("No se pudo conectar con GitHub para eliminar la foto.", exception);
        }
    }

    private String encodePath(String path) {
        return java.util.Arrays.stream(path.split("/"))
                .map(segment -> java.net.URLEncoder.encode(segment, java.nio.charset.StandardCharsets.UTF_8)
                        .replace("+", "%20"))
                .collect(java.util.stream.Collectors.joining("/"));
    }
}
