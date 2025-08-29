package com.bmi.common.io.impl;

import com.bmi.common.exception.CompositeException;
import com.bmi.common.io.models.FileSystemProperties;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class FileSystemStorageService extends AbstractStorageService {

    protected final FileSystemProperties fileSystemProperties;

    public FileSystemStorageService(FileSystemProperties fileSystemProperties) {
        this.fileSystemProperties = fileSystemProperties;
    }

    @Override
    public void store(InputStream inputStream, Path path) throws IOException {
        Path localPath = resolvePath(path);
        Files.createDirectories(localPath.getParent());
        Files.copy(inputStream, localPath, StandardCopyOption.REPLACE_EXISTING);
    }

    @Override
    public InputStream retrieve(Path path) throws IOException {
        Path localPath = resolvePath(path);
        return Files.newInputStream(localPath);
    }

    @Override
    public void delete(Path path) throws IOException {
        Path localPath = resolvePath(path);
        Files.deleteIfExists(localPath);
    }

    @Override
    public void delete(List<Path> paths) {
        List<Throwable> exceptions = paths.stream()
            .map(path -> {
                try {
                    delete(path);
                    return null;
                } catch (IOException e) {
                    return new RuntimeException(path + " " + e.getMessage(), e);
                }
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        if (exceptions.isEmpty()) {
            return;
        }
        throw new CompositeException(exceptions);
    }

    @Override
    protected Path resolvePath(Path path) {
        return Paths.get(fileSystemProperties.getLocation(), path.toString());
    }
}
