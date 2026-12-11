package com.ictis.explorer.domain.store.repository;

import com.ictis.explorer.domain.store.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StoreRepository extends JpaRepository<Store, Long> {

    List<Store> findByAddressContainingIgnoreCase(String addressPart);

    @Query("SELECT s.firstUserId, COUNT(s) FROM Store s WHERE s.firstUserId IS NOT NULL GROUP BY s.firstUserId")
    List<Object[]> countFirstStoresByUserId();
}
