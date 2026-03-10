package com.assessment.devicenotes;

import com.assessment.devicenotes.dto.CreateNoteRequest;
import com.assessment.devicenotes.repository.DeviceNoteRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DeviceNoteControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DeviceNoteRepository deviceNoteRepository;

    @BeforeEach
    void setUp() {
        deviceNoteRepository.deleteAll();
    }

    // --- POST tests ---

    @Test
    void createNote_success() throws Exception {
        String body = """
                { "note": "Device rebooted during maintenance" }
                """;

        mockMvc.perform(post("/api/v1/devices/1/notes")
                        .header("X-User", "john.doe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.deviceId").value(1))
                .andExpect(jsonPath("$.note").value("Device rebooted during maintenance"))
                .andExpect(jsonPath("$.createdBy").value("john.doe"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    void createNote_missingXUserHeader_returns400() throws Exception {
        String body = """
                { "note": "Some note" }
                """;

        mockMvc.perform(post("/api/v1/devices/1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("X-User")));
    }

    @Test
    void createNote_blankNote_returns400() throws Exception {
        String body = """
                { "note": "   " }
                """;

        mockMvc.perform(post("/api/v1/devices/1/notes")
                        .header("X-User", "john.doe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void createNote_noteTooLong_returns400() throws Exception {
        String longNote = "A".repeat(1001);
        String body = objectMapper.writeValueAsString(new CreateNoteRequestHelper(longNote));

        mockMvc.perform(post("/api/v1/devices/1/notes")
                        .header("X-User", "john.doe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("1000")));
    }

    // --- GET tests ---

    @Test
    void getNotes_returnsNotesOrderedByCreatedAtDesc() throws Exception {
        String body1 = """
                { "note": "First note" }
                """;
        String body2 = """
                { "note": "Second note" }
                """;

        mockMvc.perform(post("/api/v1/devices/42/notes")
                .header("X-User", "user1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body1));

        mockMvc.perform(post("/api/v1/devices/42/notes")
                .header("X-User", "user1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body2));

        mockMvc.perform(get("/api/v1/devices/42/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].note").value("Second note"))
                .andExpect(jsonPath("$[1].note").value("First note"));
    }

    @Test
    void getNotes_defaultLimit_returns20() throws Exception {
        for (int i = 0; i < 25; i++) {
            String body = String.format("{ \"note\": \"Note %d\" }", i);
            mockMvc.perform(post("/api/v1/devices/99/notes")
                    .header("X-User", "user1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body));
        }

        mockMvc.perform(get("/api/v1/devices/99/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(20)));
    }

    @Test
    void getNotes_invalidLimit_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/devices/1/notes").param("limit", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(get("/api/v1/devices/1/notes").param("limit", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void getNotes_emptyDevice_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/v1/devices/9999/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // Helper POJO for serialisation in tests
    record CreateNoteRequestHelper(String note) {}
}
