package com.biomedilab.common.multipart;

import org.springframework.core.io.ByteArrayResource;

public class FileMessageResource extends ByteArrayResource {

    private final String filename;

    public FileMessageResource(final byte[] byteArray, final String filename) {
        super(byteArray);
        this.filename = filename;
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    @Override
    public String getFilename() {
        return filename;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
