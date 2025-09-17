package com.bmi.bot.core.campaign.repository;

import com.bmi.bot.core.campaign.entity.CampaignUrl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CampaignUrlRepository extends JpaRepository<CampaignUrl, String>, JpaSpecificationExecutor<CampaignUrl> {
}
