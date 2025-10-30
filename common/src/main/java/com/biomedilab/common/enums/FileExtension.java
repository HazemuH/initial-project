package com.biomedilab.common.enums;

import lombok.Getter;

import java.util.EnumSet;
import java.util.stream.Stream;

@Getter
public enum FileExtension {

    CSV("text/csv", FileType.DOCUMENT, "csv"),
    DOC("application/msword", FileType.DOCUMENT, "doc"),
    DOCX("application/vnd.openxmlformats-officedocument.wordprocessingml.document", FileType.DOCUMENT, "docx"),
    XLS("application/vnd.ms-excel", FileType.DOCUMENT, "xls"),
    XLSX("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", FileType.DOCUMENT, "xlsx"),
    PDF("application/pdf", FileType.DOCUMENT, "pdf"),
    JPEG("image/jpeg", FileType.IMAGE, "jpeg"),
    JPG("image/jpeg", FileType.IMAGE, "jpg"),
    PNG("image/png", FileType.IMAGE, "png"),
    ZIP("application/zip", FileType.ARCHIVE, "zip");

    public static final EnumSet<FileExtension> DOCUMENT = EnumSet.of(CSV, DOC, DOCX, PDF, XLS, XLSX);
    public static final EnumSet<FileExtension> IMAGE = EnumSet.of(JPEG, JPG, PNG);
    public static final EnumSet<FileExtension> ARCHIVE = EnumSet.of(ZIP);
    public static final EnumSet<FileExtension> ALL = EnumSet.allOf(FileExtension.class);

    private final String mimeType;
    private final FileType fileType;
    private final String extension;

    FileExtension(String mimeType, FileType fileType, String extension) {
        this.mimeType = mimeType;
        this.fileType = fileType;
        this.extension = extension;
    }

    public static FileExtension fromExtension(String extension) {
        return Stream.of(FileExtension.values())
            .filter(fileExtension -> fileExtension.getExtension().equalsIgnoreCase(extension))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Invalid extension"));
    }

    public static FileExtension fromMimeType(String mimeType) {
        return Stream.of(FileExtension.values())
            .filter(fileExtension -> fileExtension.getMimeType().equalsIgnoreCase(mimeType))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Invalid mime type"));
    }

}
