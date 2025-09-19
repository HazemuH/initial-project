package com.bmi.bot.core.publicapi.repository;

import com.bmi.bot.core.publicapi.entity.RevisionItem;
import com.bmi.bot.core.publicapi.entity.RevisionRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RevisionItemRepository extends JpaRepository<RevisionItem, String> {
    List<RevisionItem> findByRevision(RevisionRequest revision);
}


