package com.bmi.common.io.impl;

import com.bmi.common.io.StorageService;

import java.nio.file.Path;

public abstract class AbstractStorageService implements StorageService {

    public AbstractStorageService() {
    }

    protected Path resolvePath(Path path) {
        return path;
    }

    @Override
    public String preview(Path path, String filename) {
        return null;
    }
}
