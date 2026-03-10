package com.assessment.devicenotes.repository;

import com.assessment.devicenotes.model.DeviceNote;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceNoteRepository extends JpaRepository<DeviceNote, Long> {

    /**
     * Retrieves notes for a given device ordered by creation time descending.
     * Ordering and limiting is handled at the database level via Pageable.
     */
    List<DeviceNote> findByDeviceIdOrderByCreatedAtDesc(Long deviceId, Pageable pageable);
}
