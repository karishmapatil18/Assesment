package com.assessment.devicenotes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreateNoteRequest {

    @NotBlank(message = "Note must not be blank")
    @Size(max = 1000, message = "Note must not exceed 1000 characters")
    private String note;
}
