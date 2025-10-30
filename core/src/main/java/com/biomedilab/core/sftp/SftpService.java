package com.biomedilab.core.sftp;

import java.io.InputStream;
import java.io.OutputStream;

public interface SftpService {
    void upload(String remotePath, InputStream content);
    void download(String remotePath, OutputStream out);
    java.util.List<String> list(String remoteDir);
    void delete(String remotePath);
}


