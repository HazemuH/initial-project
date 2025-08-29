package com.bmi.common.io.impl;

import com.bmi.common.enums.FileExtension;
import com.bmi.common.enums.FileType;
import com.bmi.common.error.CommonErrorCode;
import com.bmi.common.exception.ApplicationException;
import com.bmi.common.io.FileService;
import com.bmi.common.io.StorageService;
import com.bmi.common.util.PreconditionUtil;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.PushbackInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

public class FileServiceImpl implements FileService {

    private final StorageService storageService;

    private String uploadFolder;

    private Integer maxDocumentSize;

    private Integer maxImageSize;

    private Integer maxArchiveSize;

    public FileServiceImpl(StorageService storageService) {
        this.storageService = storageService;
    }

    @Override
    public String upload(MultipartFile multipartFile, EnumSet<FileExtension> fileExtensions, String groupFolder,
                         String oldPath) {
        FileExtension fileExtension = getFileExtension(multipartFile);
        validateFile(multipartFile, fileExtension, fileExtensions);
        try {
            String filename =
                UUID.randomUUID().toString() + FilenameUtils.EXTENSION_SEPARATOR + fileExtension.getExtension();
            String newPath = getRelativePath(groupFolder, filename);
            storageService.store(multipartFile.getInputStream(), getAbsolutePath(newPath));
            if (StringUtils.hasText(oldPath)) {
                storageService.delete(getAbsolutePath(oldPath));
            }
            return newPath;
        } catch (IOException exception) {
            throw new ApplicationException(CommonErrorCode.INVALID_INPUT, "upload failed");
        }
    }

    @Override
    public String copy(String sourcePath, String groupFolder) {
        try {
            String extension = FilenameUtils.getExtension(sourcePath);
            String filename = UUID.randomUUID().toString() + FilenameUtils.EXTENSION_SEPARATOR + extension;
            String newPath = getRelativePath(groupFolder, filename);
            Resource sourceFile = download(sourcePath);
            storageService.store(sourceFile.getInputStream(), getAbsolutePath(newPath));
            return newPath;
        } catch (IOException exception) {
            throw new ApplicationException(CommonErrorCode.INVALID_INPUT, "copy failed");
        }
    }

    @Override
    public Resource download(final String path) {
        PreconditionUtil.assertNotNull(path, "file not found");
        try {
            return new InputStreamResource(storageService.retrieve(getAbsolutePath(path)));
        } catch (IOException exception) {
            throw new ApplicationException(CommonErrorCode.READ_FILE_ERROR, "download failed");
        }
    }

    @Override
    public Resource downloadAsPushBackInputStream(String path) {
        PreconditionUtil.assertNotNull(path, "file not found");
        try {
            return new InputStreamResource(new PushbackInputStream(storageService.retrieve(getAbsolutePath(path))));
        } catch (IOException exception) {
            throw new ApplicationException(CommonErrorCode.READ_FILE_ERROR, "download failed");
        }
    }

    @Override
    public boolean delete(String path) {
        try {
            if (StringUtils.hasText(path)) {
                storageService.delete(getAbsolutePath(path));
                return true;
            }
            return false;
        } catch (IOException exception) {
            throw new ApplicationException(CommonErrorCode.INVALID_INPUT, "delete failed");
        }
    }

    @Override
    public String preview(String path, String filename) {
        return storageService.preview(getAbsolutePath(path), filename);
    }

    protected String getRelativePath(String groupFolder, String filename) {
        return Paths.get(groupFolder, filename).toString();
    }

    protected Path getAbsolutePath(String relativePath) {
        return Paths.get(uploadFolder, relativePath);

    }

    private String detectContentType(String location) {
		try {
			Path path = Paths.get(location);
			return Optional.ofNullable(Files.probeContentType(path)).orElse("application/octet-stream");
		} catch (Exception e) {
			return "application/octet-stream";
		}
	}

    @Value("${bmi.upload.folder}")
    protected void setUploadFolder(String uploadFolder) {
        this.uploadFolder = uploadFolder;
    }

    @Value("${bmi.upload.document.max-file-size}")
    protected void setMaxDocumentSize(Integer maxDocumentSize) {
        this.maxDocumentSize = maxDocumentSize;
    }

    @Value("${bmi.upload.image.max-file-size}")
    protected void setMaxImageSize(Integer maxImageSize) {
        this.maxImageSize = maxImageSize;
    }

    @Value("${bmi.upload.archive.max-file-size}")
    protected void setMaxArchiveSize(Integer maxArchiveSize) {
        this.maxArchiveSize = maxArchiveSize;
    }

    protected void validateFile(MultipartFile file, FileExtension fileExtension,
                                EnumSet<FileExtension> fileExtensions) {
        FileType fileType = fileExtensions.stream()
            .filter(fileExtension::equals)
            .findFirst()
            .map(FileExtension::getFileType)
            .orElseThrow(() -> new ApplicationException(CommonErrorCode.INVALID_FILE_FORMAT,
                "Failed to upload because the file format is not valid"));

        Integer maxSize;
        if (FileType.DOCUMENT.equals(fileType)) {
            maxSize = maxDocumentSize;
        } else if (FileType.IMAGE.equals(fileType)) {
            maxSize = maxImageSize;
        } else {
            maxSize = maxArchiveSize;
        }

        String maxSizeInMb = String.format("%.2f", maxSize / Math.pow(2, 20));
        PreconditionUtil.assertTrue(file.getSize() <= maxSize, CommonErrorCode.FILE_TOO_LARGE,
            fileType.name() + " size exceed " + maxSizeInMb, maxSizeInMb);
    }

    protected FileExtension getFileExtension(MultipartFile multipartFile) {
        try {
            String mimeType = detectContentType(multipartFile.getOriginalFilename());
            return FileExtension.fromMimeType(mimeType);
        } catch (IllegalArgumentException ex) {
            throw new ApplicationException(CommonErrorCode.INVALID_FILE_FORMAT,
                "Failed to upload because the file format is not valid");
        }
    }
}
