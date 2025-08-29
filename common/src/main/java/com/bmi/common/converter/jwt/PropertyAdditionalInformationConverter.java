package com.bmi.common.converter.jwt;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class PropertyAdditionalInformationConverter implements AdditionalInformationConverter {

    private final Map<String, ?> additionalInformation;

    public PropertyAdditionalInformationConverter(Map<String, ?> additionalInformation) {
        this.additionalInformation = additionalInformation;
    }

    public Map<String, Object> merge(Map<String, ?> map) {
        Map<String, Object> additionalInformation = new LinkedHashMap<>(map);
        this.additionalInformation.forEach(additionalInformation::putIfAbsent);
        return additionalInformation;
    }

    public void verify(Map<String, ?> map) {
        Map<String, Object> additionalInformation = new LinkedHashMap<>(this.additionalInformation);
        additionalInformation.forEach((key, val) -> Optional.ofNullable(map.get(key))
            .filter(val::equals)
            .orElseThrow(() -> new IllegalArgumentException(String.format("Invalid %s: %s", key, val))));
    }
}
