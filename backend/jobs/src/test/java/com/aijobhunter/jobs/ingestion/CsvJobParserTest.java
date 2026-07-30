package com.aijobhunter.jobs.ingestion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.common.error.ApiException;
import java.util.List;
import org.junit.jupiter.api.Test;

class CsvJobParserTest {

    @Test
    void parsesHeaderAliases() {
        String csv = """
                job_title,organization,job_description,remote,skills
                Java Dev,Acme,Build APIs,yes,"Java,Spring"
                """;
        List<NormalizedJob> jobs = CsvJobParser.parse(csv);
        assertEquals(1, jobs.size());
        assertEquals("Java Dev", jobs.getFirst().title());
        assertEquals("Acme", jobs.getFirst().company());
        assertTrue(jobs.getFirst().remoteAllowed());
    }

    @Test
    void emptyCsvThrows() {
        assertThrows(ApiException.class, () -> CsvJobParser.parse(""));
    }

    @Test
    void skipsRowsMissingRequiredFields() {
        String csv = """
                title,company,description
                OnlyTitle,,
                Full,Co,Desc
                """;
        List<NormalizedJob> jobs = CsvJobParser.parse(csv);
        assertEquals(1, jobs.size());
        assertEquals("Full", jobs.getFirst().title());
    }
}
