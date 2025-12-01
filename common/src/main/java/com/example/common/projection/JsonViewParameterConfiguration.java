package com.example.common.projection;

import java.util.concurrent.ConcurrentHashMap;

public interface JsonViewParameterConfiguration {

    String getQueryKey();

    ConcurrentHashMap<String, Class<?>> getValueMap();
}
