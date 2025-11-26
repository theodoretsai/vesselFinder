package com.ais.tracker.serialization;

import com.ais.tracker.model.PositionReport;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.flink.api.common.serialization.SerializationSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Flink serialization schema for PositionReport to JSON.
 */
public class PositionReportSerializationSchema implements SerializationSchema<PositionReport> {
    
    private static final Logger LOG = LoggerFactory.getLogger(PositionReportSerializationSchema.class);
    
    private transient ObjectMapper objectMapper;
    
    @Override
    public void open(InitializationContext context) throws Exception {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
    
    @Override
    public byte[] serialize(PositionReport report) {
        if (report == null) {
            return null;
        }
        LOG.debug("Serializing PositionReport to JSON: {}", report);
        
        try {
            if (objectMapper == null) {
                objectMapper = new ObjectMapper();
                objectMapper.registerModule(new JavaTimeModule());
                objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            }
            byte[] result = objectMapper.writeValueAsBytes(report);
            LOG.debug("Successfully serialized PositionReport, size: {} bytes", result.length);
            return result;
        } catch (Exception e) {
            LOG.error("Error serializing PositionReport to JSON: {}", report, e);
            return null;
        }
    }
}
