package com.bwagih.deliveryframework.shared.utility;

import com.bwagih.deliveryframework.shared.exception.DeliveryException;
import com.bwagih.deliveryframework.shared.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public final class JsonUtils {
    private JsonUtils() {}

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public static String toJson(Object obj) {
        try { return MAPPER.writeValueAsString(obj); }
        catch (JsonProcessingException e) {
            throw new DeliveryException(ErrorCode.INTERNAL_ERROR, "JSON serialisation failed", e);
        }
    }

    public static <T> T fromJson(String json, Class<T> type) {
        try { return MAPPER.readValue(json, type); }
        catch (JsonProcessingException e) {
            throw new DeliveryException(ErrorCode.INTERNAL_ERROR, "JSON deserialisation failed", e);
        }
    }
}
