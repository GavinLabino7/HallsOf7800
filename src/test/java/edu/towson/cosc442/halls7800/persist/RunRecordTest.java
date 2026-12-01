package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RunRecordTest {

    @Test
    void rejectsUnsupportedFormatVersion() {
        String record = """
                HALLS7800-RUN 2
                seed=1
                difficulty=UNDERGRADUATE
                name=Tester
                """;

        assertThrows(IllegalArgumentException.class, () -> RunRecord.parse(record));
    }

    @Test
    void rejectsRecordMissingRequiredMetadata() {
        String record = """
                HALLS7800-RUN 1
                seed=1
                difficulty=UNDERGRADUATE
                """;

        assertThrows(IllegalArgumentException.class, () -> RunRecord.parse(record));
    }
}
