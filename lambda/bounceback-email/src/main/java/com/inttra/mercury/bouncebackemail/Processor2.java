package com.inttra.mercury.bouncebackemail;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Processor2  implements RequestHandler<Object, String> {
    /**
     * Handles a Lambda Function request
     *
     * @param input   The Lambda Function input
     * @param context The Lambda execution environment context object.
     * @return The Lambda Function output
     */
    private static ObjectMapper om = new ObjectMapper();

    @Override
    public String handleRequest(Object input, Context context) {
        System.out.println(input);
        try {
            String message = om.writeValueAsString(input);
            context.getLogger().log(message);
            System.out.println(message);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        return "Done";
    }
}
