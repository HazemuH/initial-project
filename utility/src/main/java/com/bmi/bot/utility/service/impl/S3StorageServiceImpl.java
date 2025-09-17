package com.bmi.bot.utility.service.impl;

import com.bmi.bot.utility.service.S3StorageService;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.net.URL;
import java.time.Duration;

@Service
public class S3StorageServiceImpl implements S3StorageService {
	private final S3Client s3Client;
	private final S3Presigner presigner;

	public S3StorageServiceImpl() {
		Region region = Region.of(System.getenv().getOrDefault("AWS_REGION", "ap-southeast-1"));
		this.s3Client = S3Client.builder()
			.region(region)
			.credentialsProvider(DefaultCredentialsProvider.create())
			.build();
		this.presigner = S3Presigner.builder()
			.region(region)
			.credentialsProvider(DefaultCredentialsProvider.create())
			.build();
	}

	@Override
	public void upload(String bucket, String key, byte[] content, String contentType) {
		PutObjectRequest req = PutObjectRequest.builder()
			.bucket(bucket)
			.key(key)
			.contentType(contentType)
			.build();
		s3Client.putObject(req, software.amazon.awssdk.core.sync.RequestBody.fromBytes(content));
	}

	@Override
	public URL presignGet(String bucket, String key, int expirySeconds) {
		GetObjectRequest get = GetObjectRequest.builder()
			.bucket(bucket).key(key).build();
		GetObjectPresignRequest preq = GetObjectPresignRequest.builder()
			.signatureDuration(Duration.ofSeconds(expirySeconds))
			.getObjectRequest(get).build();
		return presigner.presignGetObject(preq).url();
	}
} 