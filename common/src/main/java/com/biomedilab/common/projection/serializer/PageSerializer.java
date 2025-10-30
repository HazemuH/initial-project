package com.biomedilab.common.projection.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import org.springframework.data.domain.Page;

import java.io.IOException;

public class PageSerializer extends StdSerializer<Page<?>> {

    private static final long serialVersionUID = -4477577634664184774L;

    @SuppressWarnings("unchecked")
    public PageSerializer() {
        super((Class<Page<?>>) (Class<?>) Page.class);
    }

    @Override
    public void serialize(Page<?> value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject();
        gen.writeFieldName("content");
        provider.defaultSerializeValue(value.getContent(), gen);
        gen.writeNumberField("totalPages", value.getTotalPages());
        gen.writeBooleanField("last", value.isLast());
        gen.writeNumberField("totalElements", value.getTotalElements());
        gen.writeNumberField("numberOfElements", value.getNumberOfElements());
        gen.writeFieldName("sort");
        provider.defaultSerializeValue(value.getSort(), gen);
        gen.writeBooleanField("first", value.isFirst());
        gen.writeNumberField("size", value.getSize());
        gen.writeNumberField("number", value.getNumber());
        gen.writeEndObject();
    }
}
