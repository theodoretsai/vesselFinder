package com.ais.tracker.source;

import com.ais.tracker.model.PositionReport;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Serializable;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Client for fetching AIS data from the Norwegian Coastal Administration (Kystverket) API.
 * Requires authentication with JWT token.
 */
public class NorwegianAISClient implements Serializable {
    
    private static final Logger LOG = LoggerFactory.getLogger(NorwegianAISClient.class);
    private static final long serialVersionUID = 1L;
    
    private final String apiBaseUrl;
    private final String username;
    private final String password;
    private final String boundingBox;
    private transient ObjectMapper objectMapper;
    private transient CloseableHttpClient httpClient;
    
    private String jwtToken;
    private long tokenExpiryTime;
    
    /**
     * Creates a Norwegian AIS client with default configuration.
     */
    public NorwegianAISClient() {
        this("https://kystdatahuset.no/ws/api", 
             "", 
             "", 
             "4,58,31,71");
    }
    
    /**
     * Creates a Norwegian AIS client with custom configuration.
     * 
     * @param apiBaseUrl The API base URL
     * @param username API username
     * @param password API password
     * @param boundingBox Bounding box in format "minLon,minLat,maxLon,maxLat"
     */
    public NorwegianAISClient(String apiBaseUrl, String username, String password, String boundingBox) {
        this.apiBaseUrl = apiBaseUrl;
        this.username = username;
        this.password = password;
        this.boundingBox = boundingBox;
        initializeTransientFields();
        
        LOG.info("Initialized Norwegian AIS Client with URL: {} and bbox: {}", apiBaseUrl, boundingBox);
    }
    
    /**
     * Initialize transient fields (called after deserialization).
     */
    private void initializeTransientFields() {
        if (this.objectMapper == null) {
            this.objectMapper = new ObjectMapper();
        }
        if (this.httpClient == null) {
            this.httpClient = HttpClients.createDefault();
        }
    }
    
    /**
     * Ensure transient fields are initialized.
     */
    private void ensureInitialized() {
        if (this.objectMapper == null || this.httpClient == null) {
            initializeTransientFields();
        }
    }
    
    /**
     * Authenticate and get JWT token.
     * 
     * @throws IOException if authentication fails
     */
    private void authenticate() throws IOException {
        ensureInitialized();
        String loginUrl = apiBaseUrl + "/auth/login";
        
        HttpPost request = new HttpPost(loginUrl);
        request.setHeader("Accept", "*/*");
        request.setHeader("Content-Type", "application/json");
        
        String loginPayload = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", 
                                           username, password);
        request.setEntity(new StringEntity(loginPayload));
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            
            if (statusCode == 200) {
                String responseBody = EntityUtils.toString(response.getEntity());
                JsonNode rootNode = objectMapper.readTree(responseBody);
                
                if (rootNode.has("success") && rootNode.get("success").asBoolean()) {
                    JsonNode dataNode = rootNode.get("data");
                    if (dataNode != null && dataNode.has("JWT")) {
                        jwtToken = dataNode.get("JWT").asText();
                        // Token expires after some time, refresh every 30 minutes to be safe
                        tokenExpiryTime = System.currentTimeMillis() + (30 * 60 * 1000);
                        LOG.info("Successfully authenticated with Norwegian AIS API");
                    } else {
                        throw new IOException("No JWT token in response");
                    }
                } else {
                    String msg = rootNode.has("msg") ? rootNode.get("msg").asText() : "Unknown error";
                    throw new IOException("Authentication failed: " + msg);
                }
            } else {
                throw new IOException("Authentication failed with status code: " + statusCode);
            }
        } catch (org.apache.hc.core5.http.ParseException e) {
            throw new IOException("Failed to parse authentication response", e);
        }
    }
    
    /**
     * Ensure we have a valid JWT token.
     * 
     * @throws IOException if authentication fails
     */
    private void ensureAuthenticated() throws IOException {
        if (jwtToken == null || System.currentTimeMillis() >= tokenExpiryTime) {
            authenticate();
        }
    }
    
    /**
     * Fetch position reports from the Norwegian API.
     * 
     * @return List of position reports
     * @throws IOException if the API call fails
     */
    public List<PositionReport> fetchPositionReports() throws IOException {
        ensureInitialized();
        List<PositionReport> reports = new ArrayList<>();
        
        // Ensure we're authenticated
        ensureAuthenticated();
        
        // Use the positions endpoint with time range (last 30 minutes)
        String requestUrl = apiBaseUrl + "/ais/positions/for-mmsis-time";
        
        HttpPost request = new HttpPost(requestUrl);
        request.setHeader("Accept", "application/json");
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Authorization", "Bearer " + jwtToken);
        
        // Create request payload with empty MMSI list (to get all vessels in bbox)
        // and time range of last 24 hours (to ensure data availability)
        // Format: YYYYMMDDHHmm (e.g., 201701011345)
        long endTime = System.currentTimeMillis();
        long startTime = endTime - (24 * 60 * 60 * 1000); // 24 hours ago
        
        String startStr = formatTimestamp(startTime);
        String endStr = formatTimestamp(endTime);
        
        String payload = String.format(
            "{\"mmsiIds\":[],\"start\":\"%s\",\"end\":\"%s\"}",
            startStr,
            endStr
        );
        
        request.setEntity(new StringEntity(payload));
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            
            if (statusCode == 200) {
                String responseBody = EntityUtils.toString(response.getEntity());
                reports = parseResponse(responseBody);
                LOG.debug("Fetched {} position reports from Norwegian API", reports.size());
            } else if (statusCode == 401) {
                // Token expired, re-authenticate and retry
                LOG.warn("JWT token expired, re-authenticating");
                jwtToken = null;
                ensureAuthenticated();
                return fetchPositionReports(); // Retry once
            } else {
                LOG.warn("Norwegian API returned status code: {}", statusCode);
            }
        } catch (org.apache.hc.core5.http.ParseException e) {
            throw new IOException("Failed to parse HTTP response", e);
        }
        
        return reports;
    }
    
    /**
     * Format timestamp to YYYYMMDDHHmm format required by Norwegian API.
     */
    private String formatTimestamp(long millis) {
        java.time.Instant instant = java.time.Instant.ofEpochMilli(millis);
        java.time.ZonedDateTime zdt = instant.atZone(java.time.ZoneId.of("UTC"));
        return String.format("%04d%02d%02d%02d%02d",
            zdt.getYear(),
            zdt.getMonthValue(),
            zdt.getDayOfMonth(),
            zdt.getHour(),
            zdt.getMinute()
        );
    }
    
    /**
     * Parse JSON response from Norwegian API.
     * 
     * Expected format:
     * {
     *   "success": true,
     *   "msg": "",
     *   "data": [
     *     {
     *       "mmsi": 257012340,
     *       "latitude": 59.9139,
     *       "longitude": 10.7522,
     *       "sog": 12.3,
     *       "cog": 245.0,
     *       "msgtime": "2024-01-15T10:30:00Z",
     *       "name": "VESSEL NAME",
     *       "shipType": 30
     *     }
     *   ]
     * }
     */
    private List<PositionReport> parseResponse(String responseBody) {
        ensureInitialized();
        List<PositionReport> reports = new ArrayList<>();
        
        try {
            JsonNode rootNode = objectMapper.readTree(responseBody);
            
            // Check if response is successful
            if (rootNode.has("success") && rootNode.get("success").asBoolean()) {
                JsonNode dataNode = rootNode.get("data");
                
                if (dataNode != null && dataNode.isArray()) {
                    for (JsonNode node : dataNode) {
                        try {
                            PositionReport report = parsePositionReport(node);
                            if (report != null && report.isValid()) {
                                reports.add(report);
                            }
                        } catch (Exception e) {
                            LOG.debug("Failed to parse position report: {}", e.getMessage());
                        }
                    }
                }
            } else {
                String msg = rootNode.has("msg") ? rootNode.get("msg").asText() : "Unknown error";
                LOG.warn("API returned unsuccessful response: {}", msg);
            }
        } catch (Exception e) {
            LOG.error("Failed to parse Norwegian API response", e);
        }
        
        return reports;
    }
    
    /**
     * Parse a single position report from JSON node.
     */
    private PositionReport parsePositionReport(JsonNode node) {
        try {
            // Extract MMSI
            String mmsi = node.has("mmsi") ? String.valueOf(node.get("mmsi").asLong()) : null;
            if (mmsi == null || mmsi.length() != 9) {
                return null;
            }
            
            // Extract coordinates
            double latitude = node.has("latitude") ? node.get("latitude").asDouble() : 0.0;
            double longitude = node.has("longitude") ? node.get("longitude").asDouble() : 0.0;
            
            // Extract speed and course
            double speedOverGround = node.has("sog") ? node.get("sog").asDouble() : 0.0;
            double courseOverGround = node.has("cog") ? node.get("cog").asDouble() : 0.0;
            
            // Extract timestamp
            long timestamp;
            if (node.has("msgtime")) {
                String msgtime = node.get("msgtime").asText();
                timestamp = Instant.from(DateTimeFormatter.ISO_INSTANT.parse(msgtime)).toEpochMilli();
            } else {
                timestamp = System.currentTimeMillis();
            }
            
            // Extract vessel name
            String vesselName = node.has("name") ? node.get("name").asText() : "UNKNOWN";
            
            // Extract ship type
            int shipType = node.has("shipType") ? node.get("shipType").asInt() : 0;
            
            return new PositionReport(
                mmsi,
                latitude,
                longitude,
                speedOverGround,
                courseOverGround,
                timestamp,
                vesselName,
                shipType
            );
        } catch (Exception e) {
            LOG.debug("Error parsing position report node: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Close the HTTP client.
     */
    public void close() {
        try {
            httpClient.close();
        } catch (IOException e) {
            LOG.warn("Error closing HTTP client", e);
        }
    }
}
