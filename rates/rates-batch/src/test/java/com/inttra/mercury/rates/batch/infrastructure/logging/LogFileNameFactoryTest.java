package com.inttra.mercury.rates.batch.infrastructure.logging;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LogFileNameFactoryTest {
    private final LogFileNameFactory factory = new LogFileNameFactory(() -> "RaNd0M");

    @Test
    public void shouldReturnUniqueStringOnNull() {
        String logFileName = factory.createLogFileName(null);
        assertThat(logFileName).isEqualTo("RaNd0M.log");
    }

    @Test
    public void shouldReturnUniqueStringOnBlank() {
        String logFileName = factory.createLogFileName(" ");
        assertThat(logFileName).isEqualTo("RaNd0M.log");
    }

    @Test
    public void shouldReturnUniqueNameFromFileName() {
        String originalFileName = "CRANE WORLDWIDE LOGISTICS_MAEU_P1P3E_FAK_10656915_INCREASE_2601_24.csv";
        String logFileName = factory.createLogFileName(originalFileName);
        assertThat(logFileName).isEqualTo(originalFileName + ".RaNd0M.log");
    }

    @Test
    public void shouldReturnUniqueNameFromFilePath() {
        String originalFileName = "/a/b/c/CRANE.csv";
        String logFileName = factory.createLogFileName(originalFileName);
        assertThat(logFileName).isEqualTo("CRANE.csv.RaNd0M.log");
    }

    @Test
    public void shouldReturnUniqueNameFromEndingSlash() {
        String originalFileName = "/a/b/c/CRANE/";
        String logFileName = factory.createLogFileName(originalFileName);
        assertThat(logFileName).isEqualTo("RaNd0M.log");
    }
}