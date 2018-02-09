package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalScheduleWrapper;

import java.io.*;

public class JsonMapper {

    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static void main(String args[]) throws IOException {
        File file = new File("C:\\hs.json");
        InputStream inputStream = new FileInputStream(file);
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        String line = bufferedReader.readLine();
        StringBuilder stringBuilder = new StringBuilder();
        while(line!=null){
            stringBuilder.append(line);
            line = bufferedReader.readLine();
        }
        String responseString = stringBuilder.toString();
        CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
        for(CanonicalSchedule canonicalSchedule: canonicalScheduleWrapper.getSchedule()) {
            System.out.println(canonicalSchedule.getActionType());
        }
    }
}
