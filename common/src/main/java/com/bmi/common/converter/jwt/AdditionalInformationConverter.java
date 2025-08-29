package com.bmi.common.converter.jwt;

import java.util.Map;

public interface AdditionalInformationConverter {

    Map<String, Object> merge(Map<String, ?> map);

    void verify(Map<String, ?> map);
}
