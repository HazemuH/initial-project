package com.biomedilab.core.validation.client;

import com.biomedilab.core.common.config.CardworksConfig;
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
public class CardworksClient {

    private final RestTemplate cardworksRestTemplate;
    private final CardworksConfig.CardworksProperties props;

    public CwResponse apiAccountDuplicateCheck(String pan, String ktp, String sex, String dobYyyymmdd, String customerName, String maidenName) {
        try {
            Map<String, Object> payload = buildPayload(pan, ktp, sex, dobYyyymmdd, customerName, maidenName);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> req = new HttpEntity<>(payload, headers);
            var resp = cardworksRestTemplate.postForEntity(props.getUrl(), req, Map.class);
            Map<?, ?> body = resp.getBody();
            return CwResponse.from(body);
        } catch (Exception e) {
            log.warn("Cardworks request failed: {}", e.getMessage());
            return CwResponse.error("CARDWORKS_ERROR", e.getMessage());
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

    public CwResponse verifyNik(String pan,
                                String nik,
                                String nama,
                                String genderLabel,
                                String tempatLahir,
                                String tanggalLahirDdMMyyyy,
                                String statusPerkawinan,
                                String jenisPekerjaan,
                                String namaIbu,
                                String namaPropinsi,
                                String namaKabupaten,
                                String namaKecamatan,
                                String namaKelurahan,
                                String nomorPropinsi,
                                String nomorKabupaten,
                                String nomorKecamatan,
                                String nomorKelurahan,
                                String alamat,
                                String rt,
                                String rw) {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("serviceName", "verifyNIK");
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            map.put("traceNo", now.substring(6));
            map.put("GMT", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss")));
            map.put("localDateTime", now);
            map.put("acquirerID", props.getAcquirerId());
            map.put("forwarderID", props.getForwarderId());
            map.put("channelID", props.getChannelId());
            map.put("terminalID", props.getTerminalId());
            map.put("agentID", props.getAgentId());
            map.put("PAN", pan);
            map.put("reffNo", now.substring(2) + "0125");
            map.put("currency", props.getCurrency());

            Map<String, Object> payload = new HashMap<>();
            payload.put("NIK", nik);
            payload.put("nama", nama);
            payload.put("gender", genderLabel);
            payload.put("tempatLahir", tempatLahir);
            payload.put("tanggalLahir", tanggalLahirDdMMyyyy);
            payload.put("statusPerkawinan", statusPerkawinan);
            payload.put("jenisPekerjaan", jenisPekerjaan);
            payload.put("namaIbu", namaIbu);
            payload.put("namaPropinsi", namaPropinsi);
            payload.put("namaKabupaten", namaKabupaten);
            payload.put("namaKecamatan", namaKecamatan);
            payload.put("namaKelurahan", namaKelurahan);
            payload.put("nomorPropinsi", nomorPropinsi);
            payload.put("nomorKabupaten", nomorKabupaten);
            payload.put("nomorKecamatan", nomorKecamatan);
            payload.put("nomorKelurahan", nomorKelurahan);
            payload.put("alamat", alamat);
            payload.put("RT", rt);
            payload.put("RW", rw);
            map.put("payload", payload);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> req = new HttpEntity<>(map, headers);
            var resp = cardworksRestTemplate.postForEntity(props.getUrl(), req, Map.class);
            Map<?, ?> body = resp.getBody();
            return CwResponse.from(body);
        } catch (Exception e) {
            log.warn("Cardworks verifyNIK failed: {}", e.getMessage());
            return CwResponse.error("CARDWORKS_VERIFY_NIK_ERROR", e.getMessage());
        }
    }

    public record CwResponse(boolean success, String code, String message) {
        public static CwResponse ok(String code) { return new CwResponse(true, code, "OK"); }
        public static CwResponse error(String code, String message) { return new CwResponse(false, code, message); }
        public static CwResponse from(Map<?, ?> body) {
            if (body == null) return error("NO_BODY", "Empty body");
            Object code = body.containsKey("code") ? body.get("code") : "OK";
            Object success = body.containsKey("success") ? body.get("success") : Boolean.TRUE;
            Object msg = body.containsKey("message") ? body.get("message") : "OK";
            return new CwResponse(Boolean.TRUE.equals(success), String.valueOf(code), String.valueOf(msg));
        }
    }
}


