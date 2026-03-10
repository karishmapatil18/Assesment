package com.assessment.devicenotes.service;

import com.assessment.devicenotes.dto.CreateNoteRequest;
import com.assessment.devicenotes.dto.NoteResponse;
import com.assessment.devicenotes.exception.ValidationException;
import com.assessment.devicenotes.model.DeviceNote;
import com.assessment.devicenotes.repository.DeviceNoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceNoteService {

    private static final int DEFAULT_LIMIT = 20;
    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 100;

    private final DeviceNoteRepository deviceNoteRepository;

    /**
     * Creates and persists a new note for the given device.
     * Transactional because we're writing to the database and want rollback on failure.
     */
    @Transactional
    public NoteResponse createNote(Long deviceId, CreateNoteRequest request, String createdBy) {
        validateCreateNoteRequest(request, createdBy);

        DeviceNote note = DeviceNote.builder()
                .deviceId(deviceId)
                .note(request.getNote().trim())
                .createdBy(createdBy.trim())
                .build();

        DeviceNote saved = deviceNoteRepository.save(note);
        log.info("Note created successfully - noteId={}, deviceId={}", saved.getId(), deviceId);

        return NoteResponse.from(saved);
    }

    /**
     * Retrieves notes for a device with the specified limit.
     * Read-only transaction — no need for write-level locking.
     */
    @Transactional(readOnly = true)
    public List<NoteResponse> getNotes(Long deviceId, Integer limitParam) {
        int limit = resolveLimit(limitParam);

        Pageable pageable = PageRequest.of(0, limit);
        List<DeviceNote> notes = deviceNoteRepository
                .findByDeviceIdOrderByCreatedAtDesc(deviceId, pageable);

        return notes.stream()
                .map(NoteResponse::from)
                .toList();
    }

    // --- Private validation helpers ---

    private void validateCreateNoteRequest(CreateNoteRequest request, String createdBy) {
        if (!StringUtils.hasText(createdBy)) {
            log.warn("Note creation rejected - missing or blank X-User header");
            throw new ValidationException("X-User header is required and must not be blank");
        }

        if (createdBy.trim().length() > 100) {
            log.warn("Note creation rejected - X-User value exceeds 100 characters");
            throw new ValidationException("X-User header value must not exceed 100 characters");
        }

        if (request.getNote() == null || request.getNote().isBlank()) {
            log.warn("Note creation rejected - note body is blank, deviceId context omitted at this layer");
            throw new ValidationException("Note must not be blank");
        }

        if (request.getNote().length() > 1000) {
            log.warn("Note creation rejected - note exceeds 1000 character limit (length={})", request.getNote().length());
            throw new ValidationException("Note must not exceed 1000 characters");
        }
    }

    private int resolveLimit(Integer limitParam) {
        if (limitParam == null) {
            return DEFAULT_LIMIT;
        }
        if (limitParam < MIN_LIMIT || limitParam > MAX_LIMIT) {
            log.warn("Invalid limit value requested: {}", limitParam);
            throw new ValidationException(
                    String.format("limit must be between %d and %d", MIN_LIMIT, MAX_LIMIT));
        }
        return limitParam;
    }
}
