package com.ais.tracker.serialization;

import com.ais.tracker.model.DarkPeriodEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.flink.api.common.serialization.SerializationSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Flink serialization schema for DarkPeriodEvent to JSON.
 */
public class DarkPeriodEventSerializationSchema implements SerializationSchema<DarkPeriodEvent> {
    
    private static final Logger LOG = LoggerFactory.getLogger(DarkPeriodEventSerializationSchema.class);
    
    private transient ObjectMapper objectMapper;
    
    @Override
    public void open(InitializationContext context) throws Exception {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
    
    @Override
    public byte[] serialize(DarkPeriodEvent event) {
        if (event == null) {
            return null;
        }
        
        try {
            if (objectMapper == null) {
                objectMapper = new ObjectMapper();
                objectMapper.registerModule(new JavaTimeModule());
                objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            }
            return objectMapper.writeValueAsBytes(event);
        } catch (Exception e) {
            LOG.error("Error serializing DarkPeriodEvent to JSON", e);
            return null;
        }
    }
}
