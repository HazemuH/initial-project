package com.bmi.bot.core.integration.rewards;

import com.bmi.bot.core.application.entity.RewardsBalance;
import com.bmi.bot.core.application.repository.RewardsBalanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RewardsImportService {

    private final RewardsBalanceRepository repository;

    public void importDw010(Path csvPath) {
        try {
            List<String> lines = Files.readAllLines(csvPath);
            // Expect header: phone,last4,available,expiring,expiryDate
            lines.stream().skip(1).forEach(line -> {
                String[] cols = line.split(",");
                if (cols.length >= 5) {
                    String phone = cols[0].trim();
                    String last4 = cols[1].trim();
                    Integer available = Integer.valueOf(cols[2].trim());
                    Integer expiring = Integer.valueOf(cols[3].trim());
                    String expiry = cols[4].trim();
                    RewardsBalance rb = repository.findByPhoneAndCardLast4(phone, last4)
                        .orElseGet(RewardsBalance::new);
                    rb.setPhone(phone);
                    rb.setCardLast4(last4);
                    rb.setAvailable(available);
                    rb.setExpiring(expiring);
                    rb.setExpiryDate(expiry);
                    repository.save(rb);
                }
            });
            log.info("Imported DW010 file: {}", csvPath);
        } catch (Exception ex) {
            log.error("Rewards import failed: {}", ex.getMessage());
            throw new IllegalStateException("Rewards import failed", ex);
        }
    }
}


