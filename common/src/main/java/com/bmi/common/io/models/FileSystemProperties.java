package com.bmi.common.io.models;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "local.storage")
@Getter
@Setter
public class FileSystemProperties {

    private String location;
}
