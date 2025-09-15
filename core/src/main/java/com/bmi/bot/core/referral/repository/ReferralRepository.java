package com.bmi.bot.core.referral.repository;

import com.bmi.bot.core.referral.entity.Referral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReferralRepository extends JpaRepository<Referral, String>, JpaSpecificationExecutor<Referral> {
    Optional<Referral> findByReferralCode(String referralCode);
}
