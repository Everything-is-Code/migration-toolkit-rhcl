package com.redhat.migrationtoolkit.rhcl.entity;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

/** Regression: project ↔ history bidirectional mapping must not recurse during JSON serialization. */
class ConversionHistoryEntityJsonTest {

    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private static ProjectEntity projectWithHistory() {
        ProjectEntity project = new ProjectEntity();
        project.name = "p";
        project.histories = new ArrayList<>();

        ConversionHistoryEntity history = new ConversionHistoryEntity();
        history.serviceId = "svc-1";
        history.project = project;
        project.histories.add(history);
        return project;
    }

    @Test
    void serializingProjectWithHistories_doesNotRecurse() throws Exception {
        String json = mapper.writeValueAsString(projectWithHistory());

        assertTrue(json.contains("\"svc-1\""));
    }

    @Test
    void serializingHistory_includesProjectButNotItsHistories() throws Exception {
        ConversionHistoryEntity history = projectWithHistory().histories.get(0);

        String json = mapper.writeValueAsString(history);

        assertTrue(json.contains("\"name\":\"p\""));
        assertFalse(json.contains("\"histories\""));
    }
}
