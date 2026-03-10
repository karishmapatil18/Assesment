package com.assessment.devicenotes.dto;

import com.assessment.devicenotes.model.DeviceNote;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NoteResponse {

    private Long id;
    private Long deviceId;
    private String note;
    private LocalDateTime createdAt;
    private String createdBy;

    public static NoteResponse from(DeviceNote entity) {
        return NoteResponse.builder()
                .id(entity.getId())
                .deviceId(entity.getDeviceId())
                .note(entity.getNote())
                .createdAt(entity.getCreatedAt())
                .createdBy(entity.getCreatedBy())
                .build();
    }
}
