package com.biomedilab.common.security.encryption;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties(prefix = "biomedilab.encryption")
@Getter
@Setter
@ToString
public class EncryptionProperties {

    private String currentKeyId;
    private Map<String, Key> keys;
    private String password;
    private String salt;

    @Getter
    @Setter
    @ToString
    public static class Key {

        private String password;
        private String salt;
    }

}
