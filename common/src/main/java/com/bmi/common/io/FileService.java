package com.bmi.common.io;

import com.bmi.common.enums.FileExtension;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.EnumSet;

public interface FileService {
    String upload(MultipartFile multipartFile, EnumSet<FileExtension> fileExtensions, String groupFolder, String oldPath);

    String copy(String sourcePath, String groupFolder);

    Resource download(String path);

    Resource downloadAsPushBackInputStream(String path);

    boolean delete(String path);

    String preview(String path, String filename);
}
