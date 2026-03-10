package com.assessment.devicenotes.controller;

import com.assessment.devicenotes.dto.CreateNoteRequest;
import com.assessment.devicenotes.dto.NoteResponse;
import com.assessment.devicenotes.service.DeviceNoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceNoteController {

    private final DeviceNoteService deviceNoteService;

    /**
     * POST /api/v1/devices/{deviceId}/notes
     * Creates a new note for the given device.
     */
    @PostMapping("/{deviceId}/notes")
    public ResponseEntity<NoteResponse> createNote(
            @PathVariable Long deviceId,
            @RequestHeader("X-User") String xUser,
            @Valid @RequestBody CreateNoteRequest request) {

        log.info("Received create note request - deviceId={}, user={}", deviceId, xUser);

        NoteResponse response = deviceNoteService.createNote(deviceId, request, xUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/v1/devices/{deviceId}/notes?limit=20
     * Lists notes for a device, ordered by creation time descending.
     */
    @GetMapping("/{deviceId}/notes")
    public ResponseEntity<List<NoteResponse>> getNotes(
            @PathVariable Long deviceId,
            @RequestParam(required = false) Integer limit) {

        log.info("Received list notes request - deviceId={}, limit={}", deviceId, limit);

        List<NoteResponse> notes = deviceNoteService.getNotes(deviceId, limit);
        return ResponseEntity.ok(notes);
    }
}
