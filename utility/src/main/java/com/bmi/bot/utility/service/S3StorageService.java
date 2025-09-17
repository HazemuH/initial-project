package com.bmi.bot.utility.service;

import java.net.URL;

public interface S3StorageService {
	void upload(String bucket, String key, byte[] content, String contentType);
	URL presignGet(String bucket, String key, int expirySeconds);
} 