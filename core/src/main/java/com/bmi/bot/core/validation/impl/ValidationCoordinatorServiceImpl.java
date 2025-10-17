package com.bmi.bot.core.validation.impl;

import com.bmi.bot.core.publicapi.entity.ApplicationStatus;
import com.bmi.bot.core.publicapi.entity.ApplicationTimeline;
import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import com.bmi.bot.core.publicapi.repository.ApplicationTimelineRepository;
import com.bmi.bot.core.publicapi.repository.CustomerApplicationRepository;
import com.bmi.bot.core.validation.ValidationCoordinatorService;
import com.bmi.bot.core.validation.client.CardworksClient;
import com.bmi.bot.core.validation.client.CddClient;
import com.bmi.bot.core.validation.client.DhnClient;
import com.bmi.bot.core.validation.client.WlfClient;
import com.bmi.bot.core.validation.external.CorebankClient;
import com.bmi.bot.core.validation.spi.ValidationOutcome;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ValidationCoordinatorServiceImpl implements ValidationCoordinatorService {

    private final CustomerApplicationRepository applicationRepository;
    private final ApplicationTimelineRepository timelineRepository;
    private final CorebankClient corebankClient;
    private final WlfClient wlfClient;
    private final DhnClient dhnClient;
    private final CddClient cddClient;
    private final CardworksClient cardworksClient;

    @Override
    public void startValidationPipeline(String applicationId) {
        CustomerApplication app = applicationRepository.findById(applicationId).orElse(null);
        if (app == null) return;
        log.info("[validation] Starting pipeline for appNo={} id={}", app.getApplicationNo(), app.getId());

        // Corebank CIF dedup
        long t0 = System.currentTimeMillis();
        var corebank = validateCorebank(app);
        addStepTimeline(app, "VALIDATION_CIF", corebank.isSuccess() ? "SUCCESS" : "FAILED", corebank.getCode(), t0);
        if (!corebank.isSuccess()) { reject(app, corebank.getCode(), corebank.getMessage()); return; }

        boolean cifFound = "CIF_FOUND".equalsIgnoreCase(corebank.getCode());

        // Cardworks dedup (only if CIF found)
        if (cifFound) {
            long t1 = System.currentTimeMillis();
            var cw = validateCardworks(app);
            addStepTimeline(app, "VALIDATION_DEDUP_CC", cw.isSuccess() ? "SUCCESS" : "FAILED", cw.getCode(), t1);
            if (!cw.isSuccess()) { reject(app, cw.getCode(), cw.getMessage()); return; }
        }

        // AML WLF
        long t2 = System.currentTimeMillis();
        var wlf = validateAmlWlf(app);
        addStepTimeline(app, "VALIDATION_WLF", wlf.isSuccess() ? "SUCCESS" : "FAILED", wlf.getCode(), t2);
        if (!wlf.isSuccess()) { reject(app, wlf.getCode(), wlf.getMessage()); return; }

        // AML CDD
        long t3 = System.currentTimeMillis();
        var cdd = validateAmlCdd(app);
        addStepTimeline(app, "VALIDATION_CDD", cdd.isSuccess() ? "SUCCESS" : "FAILED", cdd.getCode(), t3);
        if (!cdd.isSuccess()) { reject(app, cdd.getCode(), cdd.getMessage()); return; }

        // DHN
        long t4 = System.currentTimeMillis();
        var dhn = validateDhn(app);
        addStepTimeline(app, "VALIDATION_DHN", dhn.isSuccess() ? "SUCCESS" : "FAILED", dhn.getCode(), t4);
        if (!dhn.isSuccess()) { reject(app, dhn.getCode(), dhn.getMessage()); return; }

        // Dukcapil only when CIF not found (no dedup path)
        if (!cifFound) {
            long t5 = System.currentTimeMillis();
            var duk = validateDukcapil(app);
            addStepTimeline(app, "VALIDATION_NIK", duk.isSuccess() ? "SUCCESS" : "FAILED", duk.getCode(), t5);
            if (!duk.isSuccess()) { reject(app, duk.getCode(), duk.getMessage()); return; }
        }

        // All pass
        pass(app);
    }

    private void addStepTimeline(CustomerApplication app, String stepKey, String status, String code, long startedAtMs) {
        var tl = new ApplicationTimeline();
        tl.setApplication(app);
        tl.setStepKey(stepKey);
        tl.setStatus(status);
        tl.setMessage(code);
        tl.setCheckedAt(OffsetDateTime.now());
        timelineRepository.save(tl);
    }

    private ValidationOutcome validateCorebank(CustomerApplication app) {
        String pan = buildPanFromPayload(app);
        if (pan == null) return ValidationOutcome.ok("NOT_FOUND");
        return corebankClient.inquiryCifByCc(app, pan);
    }

    private String buildPanFromPayload(CustomerApplication app) {
        try {
            var node = new ObjectMapper().readTree(app.getPayloadJson());
            String phone = null;
            // try CC mapping: personal.contact.mobile
            var p = node.path("personal").path("contact").path("mobile");
            if (!p.isMissingNode() && p.isTextual()) phone = p.asText();
            if (phone == null || phone.isBlank()) return null;
            // normalize phone: keep digits, ensure starts with 62
            String digits = phone.replaceAll("[^0-9]", "");
            if (!digits.startsWith("62")) {
                if (digits.startsWith("0")) digits = "62" + digits.substring(1);
                else digits = "62" + digits;
            }
            String last4 = "0000";
            // If PAN last4 provided in payload (optional)
            var add = node.path("additional").path("panLast4");
            if (add.isTextual() && add.asText().matches("\\d{4}")) last4 = add.asText();
            return digits + " " + last4;
        } catch (Exception e) {
            return null;
        }
    }

    private ValidationOutcome validateCardworks(CustomerApplication app) {
        try {
            var node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(app.getPayloadJson());
            String pan = buildPanFromPayload(app);
            String ktp = node.path("personal").path("identification").path("nik").asText(null);
            String sex = node.path("personal").path("demographics").path("gender").asText(null);
            String dob = node.path("personal").path("demographics").path("dob").asText(null);
            String fullName = node.path("personal").path("fullName").asText(null);
            String maiden = node.path("personal").path("otherInfo").path("motherMaidenName").asText(null);
            var res = cardworksClient.apiAccountDuplicateCheck(pan, ktp, sex, dob, fullName, maiden);
            return res.success() ? ValidationOutcome.ok(res.code()) : ValidationOutcome.fail(res.code(), res.message());
        } catch (Exception e) {
            return ValidationOutcome.fail("CARDWORKS_ERROR", e.getMessage());
        }
    }

    private ValidationOutcome validateAmlWlf(CustomerApplication app) {
        try {
            var node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(app.getPayloadJson());
            String pan = buildPanFromPayload(app);
            String ktp = node.path("personal").path("identification").path("nik").asText(null);
            String sex = node.path("personal").path("demographics").path("gender").asText(null);
            String dob = node.path("personal").path("demographics").path("dob").asText(null);
            String fullName = node.path("personal").path("fullName").asText(null);
            String maiden = node.path("personal").path("otherInfo").path("motherMaidenName").asText(null);
            var res = wlfClient.duplicateCheck(pan, ktp, sex, dob, fullName, maiden);
            return res.success() ? ValidationOutcome.ok(res.code()) : ValidationOutcome.fail(res.code(), res.message());
        } catch (Exception e) {
            return ValidationOutcome.fail("WLF_ERROR", e.getMessage());
        }
    }

    private ValidationOutcome validateAmlCdd(CustomerApplication app) {
        try {
            var node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(app.getPayloadJson());
            String pan = buildPanFromPayload(app);
            String ktp = node.path("personal").path("identification").path("nik").asText(null);
            String sex = node.path("personal").path("demographics").path("gender").asText(null);
            String dob = node.path("personal").path("demographics").path("dob").asText(null);
            String fullName = node.path("personal").path("fullName").asText(null);
            String maiden = node.path("personal").path("otherInfo").path("motherMaidenName").asText(null);
            var res = cddClient.duplicateCheck(pan, ktp, sex, dob, fullName, maiden);
            return res.success() ? ValidationOutcome.ok(res.code()) : ValidationOutcome.fail(res.code(), res.message());
        } catch (Exception e) {
            return ValidationOutcome.fail("CDD_ERROR", e.getMessage());
        }
    }

    private ValidationOutcome validateDhn(CustomerApplication app) {
        try {
            var node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(app.getPayloadJson());
            String pan = buildPanFromPayload(app);
            String ktp = node.path("personal").path("identification").path("nik").asText(null);
            String sex = node.path("personal").path("demographics").path("gender").asText(null);
            String dob = node.path("personal").path("demographics").path("dob").asText(null);
            String fullName = node.path("personal").path("fullName").asText(null);
            String maiden = node.path("personal").path("otherInfo").path("motherMaidenName").asText(null);
            var res = dhnClient.duplicateCheck(pan, ktp, sex, dob, fullName, maiden);
            return res.success() ? ValidationOutcome.ok(res.code()) : ValidationOutcome.fail(res.code(), res.message());
        } catch (Exception e) {
            return ValidationOutcome.fail("DHN_ERROR", e.getMessage());
        }
    }

    private ValidationOutcome validateDukcapil(CustomerApplication app) {
        try {
            var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            var node = mapper.readTree(app.getPayloadJson());
            String pan = buildPanFromPayload(app);
            String nik = node.path("personal").path("identification").path("nik").asText(null);
            String fullName = node.path("personal").path("fullName").asText(null);
            String genderCode = node.path("personal").path("demographics").path("gender").asText(null);
            String genderLabel = "F".equalsIgnoreCase(genderCode) ? "Perempuan" : ("M".equalsIgnoreCase(genderCode) ? "Laki-laki" : null);
            String birthPlace = node.path("personal").path("demographics").path("birthPlace").asText(null);
            String dobYyyymmdd = node.path("personal").path("demographics").path("dob").asText(null);
            String dobDdMMyyyy = null;
            if (dobYyyymmdd != null && dobYyyymmdd.matches("\\d{8}")) {
                String y = dobYyyymmdd.substring(0, 4);
                String m = dobYyyymmdd.substring(4, 6);
                String d = dobYyyymmdd.substring(6, 8);
                dobDdMMyyyy = d + "-" + m + "-" + y;
            }
            String motherMaiden = node.path("personal").path("otherInfo").path("motherMaidenName").asText(null);

            var ktpAddr = node.path("ktpAddress");
            String nomorProv = ktpAddr.path("idProvinsi").asText(null);
            String nomorKab = ktpAddr.path("idKota").asText(null);
            String nomorKec = ktpAddr.path("idKecamatan").asText(null);
            String nomorKel = ktpAddr.path("idKelurahan").asText(null);
            String alamat = ktpAddr.path("idAddressLine").asText(null);
            String rt = ktpAddr.path("idRT").asText(null);
            String rw = ktpAddr.path("idRW").asText(null);

            // Optional fields without labels available – send blanks for names
            String statusPerkawinan = node.path("personal").path("otherInfo").path("maritalStatus").asText("");
            String jenisPekerjaan = node.path("employment").path("jobCode").asText("");

            var res = cardworksClient.verifyNik(
                pan,
                nik,
                fullName,
                genderLabel,
                birthPlace,
                dobDdMMyyyy,
                statusPerkawinan,
                jenisPekerjaan,
                motherMaiden,
                "", // namaPropinsi (unknown label)
                "", // namaKabupaten
                "", // namaKecamatan
                "", // namaKelurahan
                nomorProv,
                nomorKab,
                nomorKec,
                nomorKel,
                alamat,
                rt,
                rw
            );
            return res.success() ? ValidationOutcome.ok(res.code()) : ValidationOutcome.fail(res.code(), res.message());
        } catch (Exception e) {
            return ValidationOutcome.fail("DUKCAPIL_ERROR", e.getMessage());
        }
    }

    private void reject(CustomerApplication app, String reasonCode, String message) {
        app.setStatus(ApplicationStatus.REJECTED.name());
        applicationRepository.save(app);
        var tl = new ApplicationTimeline();
        tl.setApplication(app);
        tl.setStepKey("VALIDATION_FAILED");
        tl.setStatus("FAILED");
        tl.setMessage(reasonCode + (message != null ? (": " + message) : ""));
        tl.setCheckedAt(OffsetDateTime.now());
        timelineRepository.save(tl);
    }

    private void pass(CustomerApplication app) {
        app.setStatus(ApplicationStatus.READY_TO_SENT.name());
        applicationRepository.save(app);
        var tl = new ApplicationTimeline();
        tl.setApplication(app);
        tl.setStepKey("VALIDATION_PASSED");
        tl.setStatus("SUCCESS");
        tl.setMessage("All checks passed");
        tl.setCheckedAt(OffsetDateTime.now());
        timelineRepository.save(tl);
    }
}


