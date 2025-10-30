package com.biomedilab.core.validation.client;

import com.biomedilab.core.common.config.DhnConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DhnClient {

    private final RestTemplate dhnRestTemplate;
    private final DhnConfig.DhnProperties props;

    public DhnResponse duplicateCheck(String pan, String ktp, String sex, String dobYyyymmdd, String customerName, String maidenName) {
        try {
            Map<String, Object> payload = buildPayload(pan, ktp, sex, dobYyyymmdd, customerName, maidenName);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> req = new HttpEntity<>(payload, headers);
            var resp = dhnRestTemplate.postForEntity(props.getUrl(), req, Map.class);
            Map<?, ?> body = resp.getBody();
            return DhnResponse.from(body);
        } catch (Exception e) {
            log.warn("DHN request failed: {}", e.getMessage());
            return DhnResponse.error("DHN_ERROR", e.getMessage());
        }
    }

    private Map<String, Object> buildPayload(String pan, String ktp, String sex, String dobYyyymmdd, String customerName, String maidenName) {
        Map<String, Object> map = new HashMap<>();
        map.put("serviceName", props.getServiceName());
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        map.put("traceNo", now.substring(6));
        map.put("reffNo", now.substring(2) + "000000");
        map.put("channelID", props.getChannelId());
        map.put("terminalID", props.getTerminalId());
        map.put("agentID", props.getAgentId());
        map.put("localDateTime", now);
        map.put("acquirerID", props.getAcquirerId());
        map.put("forwarderID", props.getForwarderId());
        map.put("currency", props.getCurrency());
        map.put("PAN", pan);
        map.put("GMT", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss")));
        Map<String, Object> cust = new HashMap<>();
        cust.put("ktp", ktp);
        cust.put("sex", sex);
        cust.put("dateOfBirth", dobYyyymmdd);
        cust.put("customerName", customerName);
        cust.put("maidenName", maidenName);
        map.put("customer", cust);
        return map;
    }

    public record DhnResponse(boolean success, String code, String message) {
        public static DhnResponse ok(String code) { return new DhnResponse(true, code, "OK"); }
        public static DhnResponse error(String code, String message) { return new DhnResponse(false, code, message); }
        public static DhnResponse from(Map<?, ?> body) {
            if (body == null) return error("NO_BODY", "Empty body");
            Object code = body.containsKey("code") ? body.get("code") : "OK";
            Object success = body.containsKey("success") ? body.get("success") : Boolean.TRUE;
            Object msg = body.containsKey("message") ? body.get("message") : "OK";
            return new DhnResponse(Boolean.TRUE.equals(success), String.valueOf(code), String.valueOf(msg));
        }
    }
}


