package com.biomedilab.common.storage.impl;

import com.biomedilab.common.storage.ObjectStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.net.URI;
import java.net.URL;
import java.time.Duration;

@Service
@Slf4j
public class S3ObjectStorageService implements ObjectStorageService {
    private final S3Client s3Client;
    private final S3Presigner presigner;

    public S3ObjectStorageService(
            @Value("${storage.s3.endpoint:}") String endpoint,
            @Value("${storage.s3.region:us-east-1}") String regionId,
            @Value("${storage.s3.force-path-style:true}") boolean forcePath,
            @Value("${storage.s3.access-key:}") String accessKey,
            @Value("${storage.s3.secret-key:}") String secretKey
    ) {
        Region region = Region.of(regionId);

        AwsCredentialsProvider creds = (!accessKey.isBlank() && !secretKey.isBlank())
            ? StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey))
            : DefaultCredentialsProvider.create();

        S3Configuration s3conf = S3Configuration.builder()
            .pathStyleAccessEnabled(forcePath)
            .build();

        S3ClientBuilder cb = S3Client.builder()
            .region(region)
            .credentialsProvider(creds)
            .serviceConfiguration(s3conf);
        S3Presigner.Builder pb = S3Presigner.builder()
            .region(region)
            .credentialsProvider(creds)
            .serviceConfiguration(s3conf);
        if (!endpoint.isBlank()) {
            URI uri = URI.create(endpoint);
            cb = cb.endpointOverride(uri);
            pb = pb.endpointOverride(uri);
        }
        this.s3Client = cb.build();
        this.presigner = pb.build();
        log.info("S3 client initialized: endpoint='{}', region='{}', pathStyle={}, credentials='{}'",
            endpoint == null || endpoint.isBlank() ? "<default>" : endpoint,
            region.id(),
            forcePath,
            creds.getClass().getSimpleName());
    }

    @Override
    public void upload(String bucket, String key, byte[] content, String contentType) {
        int size = content == null ? 0 : content.length;
        log.info("S3 putObject start: bucket='{}', key='{}', contentType='{}', size={}B", bucket, key, contentType, size);
        PutObjectRequest req = PutObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .contentType(contentType)
            .build();
        PutObjectResponse resp = s3Client.putObject(req, RequestBody.fromBytes(content));
        log.info("S3 putObject done: bucket='{}', key='{}', eTag='{}', versionId='{}'", bucket, key, resp.eTag(), resp.versionId());
    }

    @Override
    public URL presignGet(String bucket, String key, int expirySeconds) {
        log.debug("S3 presign GET start: bucket='{}', key='{}', expirySeconds={}s", bucket, key, expirySeconds);
        GetObjectRequest get = GetObjectRequest.builder().bucket(bucket).key(key).build();
        GetObjectPresignRequest preq = GetObjectPresignRequest.builder()
            .signatureDuration(Duration.ofSeconds(expirySeconds))
            .getObjectRequest(get)
            .build();
        URL url = presigner.presignGetObject(preq).url();
        log.debug("S3 presign GET done: bucket='{}', key='{}', url='{}'", bucket, key, url);
        return url;
    }

    @Override
    public URL presignGetFirstMatch(String bucket, String prefix, int expirySeconds) {
        log.info("S3 presign by prefix: bucket='{}', prefix='{}'", bucket, prefix);
        ListObjectsV2Request req = ListObjectsV2Request.builder()
            .bucket(bucket)
            .prefix(prefix)
            .maxKeys(10)
            .build();
        ListObjectsV2Response list = s3Client.listObjectsV2(req);
        if (list.contents().isEmpty()) {
            throw new IllegalArgumentException("No object found for prefix: " + prefix);
        }
        String key = list.contents().stream()
            .map(S3Object::key)
            .filter(k -> k.equals(prefix) || k.startsWith(prefix))
            .findFirst()
            .orElse(list.contents().get(0).key());
        return presignGet(bucket, key, expirySeconds);
    }

    @Override
    public String streamFirstMatch(String bucket, String prefix, java.io.OutputStream outputStream) throws java.io.IOException {
        ListObjectsV2Request req = ListObjectsV2Request.builder()
            .bucket(bucket)
            .prefix(prefix)
            .maxKeys(10)
            .build();
        ListObjectsV2Response list = s3Client.listObjectsV2(req);
        if (list.contents().isEmpty()) {
            throw new IllegalArgumentException("No object found for prefix: " + prefix);
        }
        String key = list.contents().get(0).key();
        GetObjectRequest get = GetObjectRequest.builder().bucket(bucket).key(key).build();
        try (software.amazon.awssdk.core.ResponseInputStream<software.amazon.awssdk.services.s3.model.GetObjectResponse> in = s3Client.getObject(get)) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) {
                outputStream.write(buffer, 0, n);
            }
            outputStream.flush();
        }
        return key;
    }

    @Override
    public String firstMatchContentType(String bucket, String prefix) {
        ListObjectsV2Request req = ListObjectsV2Request.builder()
            .bucket(bucket)
            .prefix(prefix)
            .maxKeys(1)
            .build();
        ListObjectsV2Response list = s3Client.listObjectsV2(req);
        if (list.contents().isEmpty()) {
            return org.springframework.http.MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
        String key = list.contents().get(0).key();
        // Try a HEAD via presign or getObject metadata; fall back to guess by extension
        try {
            software.amazon.awssdk.services.s3.model.HeadObjectRequest head = software.amazon.awssdk.services.s3.model.HeadObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();
            software.amazon.awssdk.services.s3.model.HeadObjectResponse meta = s3Client.headObject(head);
            String ct = meta.contentType();
            if (ct != null && !ct.isBlank()) return ct;
        } catch (Exception ignore) { }
        String lower = key.toLowerCase(java.util.Locale.ROOT);
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return org.springframework.http.MediaType.IMAGE_JPEG_VALUE;
        if (lower.endsWith(".png")) return org.springframework.http.MediaType.IMAGE_PNG_VALUE;
        if (lower.endsWith(".gif")) return org.springframework.http.MediaType.IMAGE_GIF_VALUE;
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".avif")) return "image/avif";
        if (lower.endsWith(".pdf")) return "application/pdf";
        return org.springframework.http.MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }
}


