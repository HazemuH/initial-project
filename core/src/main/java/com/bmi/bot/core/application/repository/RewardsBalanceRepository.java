package com.bmi.bot.core.application.repository;

import com.bmi.bot.core.application.entity.RewardsBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RewardsBalanceRepository extends JpaRepository<RewardsBalance, String> {
    Optional<RewardsBalance> findByPhoneAndCardLast4(String phone, String cardLast4);
}


