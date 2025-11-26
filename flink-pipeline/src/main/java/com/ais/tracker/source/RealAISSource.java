package com.ais.tracker.source;

import com.ais.tracker.model.PositionReport;
import org.apache.flink.streaming.api.functions.source.SourceFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * Real AIS Source that fetches data from external APIs with retry logic and circuit breaker.
 */
public class RealAISSource implements SourceFunction<PositionReport> {
    
    private static final Logger LOG = LoggerFactory.getLogger(RealAISSource.class);
    
    private volatile boolean running = true;
    
    private final NorwegianAISClient norwegianClient;
    private final int pollingIntervalSeconds;
    
    // Retry configuration
    private static final int[] RETRY_DELAYS_MS = {1000, 2000, 4000, 8000, 60000}; // 1s, 2s, 4s, 8s, 60s max
    
    // Circuit breaker configuration
    private static final int CIRCUIT_BREAKER_THRESHOLD = 5; // failures before opening circuit
    private static final long CIRCUIT_BREAKER_TIMEOUT_MS = 5 * 60 * 1000; // 5 minutes
    
    private int consecutiveFailures = 0;
    private long circuitBreakerOpenedAt = 0;
    private boolean circuitBreakerOpen = false;
    
    /**
     * Creates a Real AIS Source with default configuration.
     */
    public RealAISSource() {
        this(new NorwegianAISClient(), 30);
    }
    
    /**
     * Creates a Real AIS Source with custom configuration.
     * 
     * @param norwegianClient The Norwegian API client
     * @param pollingIntervalSeconds Polling interval in seconds
     */
    public RealAISSource(NorwegianAISClient norwegianClient, int pollingIntervalSeconds) {
        this.norwegianClient = norwegianClient;
        this.pollingIntervalSeconds = pollingIntervalSeconds;
    }
    
    /**
     * Creates a Real AIS Source with custom API credentials.
     * 
     * @param apiBaseUrl The API base URL
     * @param username API username
     * @param password API password
     * @param boundingBox Geographic bounding box
     * @param pollingIntervalSeconds Polling interval in seconds
     */
    public RealAISSource(String apiBaseUrl, String username, String password, 
                        String boundingBox, int pollingIntervalSeconds) {
        this.norwegianClient = new NorwegianAISClient(apiBaseUrl, username, password, boundingBox);
        this.pollingIntervalSeconds = pollingIntervalSeconds;
    }
    
    @Override
    public void run(SourceContext<PositionReport> ctx) throws Exception {
        LOG.info("Starting Real AIS Source with polling interval: {} seconds", pollingIntervalSeconds);
        
        while (running) {
            try {
                // Check circuit breaker
                if (circuitBreakerOpen) {
                    long timeSinceOpened = System.currentTimeMillis() - circuitBreakerOpenedAt;
                    if (timeSinceOpened >= CIRCUIT_BREAKER_TIMEOUT_MS) {
                        LOG.info("Circuit breaker timeout elapsed, attempting to close circuit");
                        circuitBreakerOpen = false;
                        consecutiveFailures = 0;
                    } else {
                        LOG.debug("Circuit breaker open, waiting {} ms", 
                                 CIRCUIT_BREAKER_TIMEOUT_MS - timeSinceOpened);
                        Thread.sleep(Math.min(pollingIntervalSeconds * 1000, 
                                            CIRCUIT_BREAKER_TIMEOUT_MS - timeSinceOpened));
                        continue;
                    }
                }
                
                // Fetch position reports with retry logic
                List<PositionReport> reports = fetchWithRetry();
                
                if (reports != null && !reports.isEmpty()) {
                    synchronized (ctx.getCheckpointLock()) {
                        for (PositionReport report : reports) {
                            ctx.collect(report);
                        }
                    }
                    
                    // Reset failure counter on success
                    consecutiveFailures = 0;
                    LOG.debug("Successfully fetched and emitted {} position reports", reports.size());
                } else {
                    LOG.debug("No position reports fetched");
                }
                
                // Sleep until next polling interval
                Thread.sleep(pollingIntervalSeconds * 1000);
                
            } catch (Exception e) {
                LOG.error("Error in Real AIS Source main loop", e);
                handleFailure();
            }
        }
        
        // Cleanup
        norwegianClient.close();
        LOG.info("Real AIS Source stopped");
    }
    
    @Override
    public void cancel() {
        running = false;
    }
    
    /**
     * Fetch position reports with exponential backoff retry logic.
     */
    private List<PositionReport> fetchWithRetry() {
        for (int attempt = 0; attempt < RETRY_DELAYS_MS.length; attempt++) {
            try {
                List<PositionReport> reports = norwegianClient.fetchPositionReports();
                return reports;
            } catch (IOException e) {
                LOG.warn("Attempt {} failed to fetch position reports: {}", 
                        attempt + 1, e.getMessage());
                
                // If not the last attempt, wait before retrying
                if (attempt < RETRY_DELAYS_MS.length - 1) {
                    try {
                        Thread.sleep(RETRY_DELAYS_MS[attempt]);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        LOG.warn("Retry sleep interrupted");
                        return null;
                    }
                }
            }
        }
        
        // All retries failed
        handleFailure();
        return null;
    }
    
    /**
     * Handle failure by incrementing counter and potentially opening circuit breaker.
     */
    private void handleFailure() {
        consecutiveFailures++;
        LOG.warn("Consecutive failures: {}/{}", consecutiveFailures, CIRCUIT_BREAKER_THRESHOLD);
        
        if (consecutiveFailures >= CIRCUIT_BREAKER_THRESHOLD) {
            circuitBreakerOpen = true;
            circuitBreakerOpenedAt = System.currentTimeMillis();
            LOG.error("Circuit breaker opened after {} consecutive failures. " +
                     "Will retry after {} minutes", 
                     consecutiveFailures, CIRCUIT_BREAKER_TIMEOUT_MS / (60 * 1000));
        }
    }
}
