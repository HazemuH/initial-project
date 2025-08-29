package com.bmi.common.io;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;

public interface StorageService {

    void store(InputStream inputStream, Path path) throws IOException;

    InputStream retrieve(Path path) throws IOException;

    void delete(Path path) throws IOException;

    void delete(List<Path> paths);

    String preview(Path path, String filename);
}
