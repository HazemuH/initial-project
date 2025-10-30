package com.biomedilab.common.projection.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import org.springframework.data.domain.Sort;

import java.io.IOException;

public class OrderSerializer extends StdSerializer<Sort.Order> {

    private static final long serialVersionUID = -2338835253699879717L;

    public OrderSerializer() {
        super(Sort.Order.class);
    }

    @Override
    public void serialize(Sort.Order value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject();
        gen.writeStringField("direction", value.getDirection().name());
        gen.writeStringField("property", value.getProperty());
        gen.writeBooleanField("ignoreCase", value.isIgnoreCase());
        gen.writeStringField("nullHandling", value.getNullHandling().name());
        gen.writeBooleanField("ascending", value.isAscending());
        gen.writeBooleanField("descending", value.isDescending());
        gen.writeEndObject();
    }
}
