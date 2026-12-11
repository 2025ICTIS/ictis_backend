package com.ictis.explorer.domain.store.repository;

import com.ictis.explorer.domain.store.entity.StoreVisit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreVisitRepository extends JpaRepository<StoreVisit, Long> {

    boolean existsByUserIdAndStoreId(Long userId, Long storeId);

    long countByUserId(Long userId);
}
