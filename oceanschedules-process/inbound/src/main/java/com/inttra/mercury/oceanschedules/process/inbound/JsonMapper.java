package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalScheduleWrapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.Port;

import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.CanonicalPredicates.*;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.PortPredicates.*;
import static com.inttra.mercury.oceanschedules.process.inbound.Predicates.filterSchedules.*;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.File;
import java.io.FileInputStream;
import java.io.BufferedReader;
import java.util.List;
import java.util.function.Predicate;

public class JsonMapper {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static void main(String args[]) throws IOException {
        File file = new File("C:\\hs.json");
        InputStream inputStream = new FileInputStream(file);
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        String line = bufferedReader.readLine();
        StringBuilder stringBuilder = new StringBuilder();
        while (line != null) {
            stringBuilder.append(line);
            line = bufferedReader.readLine();
        }
        String responseString = stringBuilder.toString();
        CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
        Predicate<CanonicalSchedule> canonicalSchedulePredicate = buildCanonicalPredicates();
        Predicate<Port> portPredicate = buildPortPredicates();
        List<CanonicalSchedule> canonicalSchedules = filterCanonicalSchedules(canonicalScheduleWrapper.getSchedule(), canonicalSchedulePredicate, portPredicate);
        for (CanonicalSchedule canonicalSchedule : canonicalSchedules) {
            canonicalSchedule.getPorts()
                    .forEach(p -> {
                        if (p.getUnLocCode().equalsIgnoreCase("BLAH")) {
                            System.out.println("Failed");
                        }
                    });
        }
    }
}

