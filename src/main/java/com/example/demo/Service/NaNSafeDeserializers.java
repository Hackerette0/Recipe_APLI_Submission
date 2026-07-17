package com.example.demo.service;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;

public class NaNSafeDeserializers {

    public static class SafeFloatDeserializer extends StdDeserializer<Float> {
        public SafeFloatDeserializer() { super(Float.class); }
        @Override
        public Float deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            if (p.currentToken() == JsonToken.VALUE_NULL) return null;
            try {
                float v = p.getFloatValue();
                return Float.isNaN(v) ? null : v;
            } catch (Exception e) {
                return null; // covers "NaN" string, malformed numbers, etc.
            }
        }
    }

    public static class SafeIntegerDeserializer extends StdDeserializer<Integer> {
        public SafeIntegerDeserializer() { super(Integer.class); }
        @Override
        public Integer deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            if (p.currentToken() == JsonToken.VALUE_NULL) return null;
            try {
                double v = p.getDoubleValue(); // read as double first — catches "NaN" cleanly
                return Double.isNaN(v) ? null : (int) v;
            } catch (Exception e) {
                return null;
            }
        }
    }
}
