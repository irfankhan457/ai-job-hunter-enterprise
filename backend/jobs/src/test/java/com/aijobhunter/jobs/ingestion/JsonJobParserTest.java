package com.aijobhunter.jobs.ingestion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.common.error.ApiException;
import java.util.List;
import org.junit.jupiter.api.Test;

class JsonJobParserTest {

    @Test
    void parsesJobsArrayWrapper() {
        String json = """
                {"jobs":[{"title":"Backend","company":"Acme","description":"Do work","remote":true}]}
                """;
        List<NormalizedJob> jobs = JsonJobParser.parse(json);
        assertEquals(1, jobs.size());
        assertTrue(jobs.getFirst().remoteAllowed());
    }

    @Test
    void parsesBareArray() {
        String json = """
                [{"title":"A","company":"B","description":"C"}]
                """;
        assertEquals(1, JsonJobParser.parse(json).size());
    }

    @Test
    void rejectsMissingRequiredFields() {
        assertThrows(ApiException.class, () -> JsonJobParser.parse("{\"title\":\"only\"}"));
    }
}
