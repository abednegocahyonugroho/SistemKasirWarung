package service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import config.ApiConfig;
import exception.ApiException;
import model.Barang;
import model.IBarangService;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BarangService implements IBarangService {

    private static final String HEADER_ACCEPT = "Accept";
    private static final String HEADER_CONTENT_TYPE = "Content-Type";
    private static final String APPLICATION_JSON = "application/json";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public BarangService() {
        this(
                HttpClient.newBuilder()
                        .connectTimeout(ApiConfig.getRequestTimeout())
                        .build(),
                ApiConfig.getBarangBaseUrl()
        );
    }

    public BarangService(HttpClient httpClient, String baseUrl) {
        this.httpClient = httpClient;
        this.baseUrl = baseUrl;
        this.objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public void insertBarang(Barang barang) {
        try {
            String json = objectMapper.writeValueAsString(barang);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl))
                    .timeout(ApiConfig.getRequestTimeout())
                    .header(HEADER_ACCEPT, APPLICATION_JSON)
                    .header(HEADER_CONTENT_TYPE, APPLICATION_JSON)
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = sendRequest(request);
            if (response.statusCode() != 201 && response.statusCode() != 200) {
                throw new ApiException(
                        response.statusCode(),
                        extractErrorMessage(response.body(), response.statusCode())
                );
            }
        } catch (IOException ex) {
            throw new ApiException(0, "Gagal menyiapkan data JSON barang: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Barang> getAllBarang() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(ApiConfig.getRequestTimeout())
                .header(HEADER_ACCEPT, APPLICATION_JSON)
                .GET()
                .build();

        HttpResponse<String> response = sendRequest(request);
        if (response.statusCode() != 200) {
            throw new ApiException(
                    response.statusCode(),
                    extractErrorMessage(response.body(), response.statusCode())
            );
        }

        try {
            return objectMapper.readValue(response.body(), new TypeReference<List<Barang>>() {});
        } catch (IOException ex) {
            throw new ApiException(response.statusCode(), "Gagal membaca respons JSON dari server", ex);
        }
    }

    @Override
    public Barang getBarangById(String id) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildItemUrl(id)))
                .timeout(ApiConfig.getRequestTimeout())
                .header(HEADER_ACCEPT, APPLICATION_JSON)
                .GET()
                .build();

        HttpResponse<String> response = sendRequest(request);
        if (response.statusCode() == 404) {
            return null;
        }
        if (response.statusCode() != 200) {
            throw new ApiException(
                    response.statusCode(),
                    extractErrorMessage(response.body(), response.statusCode())
            );
        }

        try {
            return objectMapper.readValue(response.body(), Barang.class);
        } catch (IOException ex) {
            throw new ApiException(response.statusCode(), "Gagal membaca detail JSON barang dari server", ex);
        }
    }

    @Override
    public void updateBarang(Barang barang) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("namaBarang", barang.getNamaBarang());
            payload.put("hargaJual", barang.getHargaJual());
            payload.put("stokBarang", barang.getStokBarang());
            payload.put("batasStokMinimum", barang.getBatasStokMinimum());

            String json = objectMapper.writeValueAsString(payload);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(buildItemUrl(barang.getIdBarang())))
                    .timeout(ApiConfig.getRequestTimeout())
                    .header(HEADER_ACCEPT, APPLICATION_JSON)
                    .header(HEADER_CONTENT_TYPE, APPLICATION_JSON)
                    .PUT(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = sendRequest(request);
            if (response.statusCode() != 200) {
                throw new ApiException(
                        response.statusCode(),
                        extractErrorMessage(response.body(), response.statusCode())
                );
            }
        } catch (IOException ex) {
            throw new ApiException(0, "Gagal menyiapkan data JSON pembaruan barang: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void deleteBarang(String id) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildItemUrl(id)))
                .timeout(ApiConfig.getRequestTimeout())
                .header(HEADER_ACCEPT, APPLICATION_JSON)
                .DELETE()
                .build();

        HttpResponse<String> response = sendRequest(request);
        if (response.statusCode() != 204 && response.statusCode() != 200) {
            throw new ApiException(
                    response.statusCode(),
                    extractErrorMessage(response.body(), response.statusCode())
            );
        }
    }

    private HttpResponse<String> sendRequest(HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "Permintaan ke server Backend dibatalkan", ex);
        } catch (IOException ex) {
            throw new ApiException(
                    0,
                    "Tidak dapat terhubung ke server Backend (" + baseUrl + "). Pastikan Backend sudah berjalan.",
                    ex
            );
        }
    }

    private String buildItemUrl(String id) {
        String encodedId = URLEncoder.encode(id, StandardCharsets.UTF_8).replace("+", "%20");
        return baseUrl + "/" + encodedId;
    }

    private String extractErrorMessage(String body, int statusCode) {
        if (body != null && !body.isBlank()) {
            try {
                JsonNode root = objectMapper.readTree(body);
                if (root.hasNonNull("message")) {
                    return root.get("message").asText();
                }
            } catch (IOException ignored) {
                // Gunakan pesan fallback jika respons bukan JSON
            }
        }
        return "Permintaan gagal dengan kode status HTTP " + statusCode;
    }
}
