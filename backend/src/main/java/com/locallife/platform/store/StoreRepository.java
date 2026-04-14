package com.locallife.platform.store;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long> {

    List<Store> findTop100ByOrderByIdAsc();

    Optional<Store> findFirstByOwnerUserIdOrderByIdAsc(Long ownerUserId);
}
