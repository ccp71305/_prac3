package com.inttra.mercury.aw.uploads.infrastructure.clock;

import com.google.inject.Provider;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static com.google.common.base.Preconditions.checkNotNull;

@Slf4j
public class DeterministicClockProvider implements Provider<Clock> {
    private String file;

    public DeterministicClockProvider(String file) {
        this.file = checkNotNull(file, "file");
    }

    @Override
    public synchronized Clock get() {
        try (BufferedReader r = Files.newBufferedReader(Paths.get(file), Charset.defaultCharset())) {
            Optional<String> timeString = r.lines().findFirst();
            return timeString.map(Instant::parse)
                    .map(epoch -> Clock.fixed(epoch, ZoneOffset.UTC))
                    .orElseThrow(() -> new RuntimeException("Cannot get clock from file"));
        } catch (FileNotFoundException e) {
            log.error("Cannot find file for dynamic clock time.");
        } catch (Exception e) {
            log.error("Cannot read clock time from file.");
        }
        throw new RuntimeException("Cannot get clock from file");
    }
}
