package com.nearbyaccommodation.repository;

import com.nearbyaccommodation.entity.Snapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SnapshotRepository extends JpaRepository<Snapshot, Long> {
}
