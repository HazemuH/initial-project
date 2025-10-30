package com.biomedilab.common.projection.serializer;

import com.biomedilab.common.base.entity.Contents;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class ContentsSerializer extends StdSerializer<Contents<?>> {

    private static final long serialVersionUID = 7033429548569125378L;

    @SuppressWarnings("unchecked")
    public ContentsSerializer() {
        super((Class<Contents<?>>) (Class<?>) Contents.class);
    }

    @Override
    public void serialize(Contents<?> value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject();
        gen.writeFieldName("content");
        provider.defaultSerializeValue(value.getContent(), gen);
        gen.writeEndObject();
    }
}
