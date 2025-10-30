package com.biomedilab.common.storage;

import java.net.URL;

public interface ObjectStorageService {
    void upload(String bucket, String key, byte[] content, String contentType);
    URL presignGet(String bucket, String key, int expirySeconds);
    URL presignGetFirstMatch(String bucket, String prefix, int expirySeconds);
    String streamFirstMatch(String bucket, String prefix, java.io.OutputStream outputStream) throws java.io.IOException;
    String firstMatchContentType(String bucket, String prefix);
}




