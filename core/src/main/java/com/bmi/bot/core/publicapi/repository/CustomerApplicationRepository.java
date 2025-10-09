package com.bmi.bot.core.publicapi.repository;

import com.bmi.bot.core.publicapi.entity.CustomerApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerApplicationRepository extends JpaRepository<CustomerApplication, String>, JpaSpecificationExecutor<CustomerApplication> {
    Optional<CustomerApplication> findByApplicationNo(String applicationNo);

    @Query("select count(c) from CustomerApplication c where c.applicantNik = :nik and c.status not in ('APPROVED','REJECTED')")
    long countActiveByNik(@Param("nik") String nik);

    Optional<CustomerApplication> findFirstByApplicantNikAndStatusOrderByUpdatedAtDesc(String applicantNik, String status);
}


