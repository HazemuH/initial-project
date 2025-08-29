package com.bmi.common.io.models;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cloud.aws.s3")
@Getter
@Setter
public class AmazonS3Properties {

    private String bucket;

    private long expiration;
}
