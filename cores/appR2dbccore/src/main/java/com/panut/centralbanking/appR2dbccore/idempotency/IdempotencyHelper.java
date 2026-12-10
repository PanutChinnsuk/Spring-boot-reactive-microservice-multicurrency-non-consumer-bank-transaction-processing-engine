package com.panut.centralbanking.appR2dbccore.idempotency;



import com.panut.centralbanking.appcore.common.response.CommonResult;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;


public class IdempotencyHelper {
    private static final ObjectMapper objectMapper = new ObjectMapper();



    public static String objectToContent(final Object any) {
        try {
            return objectMapper
                    .writeValueAsString(any);
        }catch (Exception e) {
            return """
                    {
                        "status" : "Successful Operation"
                    }
                    """;
        }
    }


    public static <T> T contentToObject(final String json,
                                        final Class<T> resultObject) {
        try {
            var result = objectMapper
                    .readValue(json, resultObject);

            return result;
        }catch (Exception e) {
            return null;
        }
    }

    public static <T> CommonResult<T> contentToObjectResponse(final String json,
                                   final Class<T> resultObject) {
        try {
            var result = objectMapper
                    .readValue(json, resultObject);

            return new CommonResult<>(result);
        }catch (Exception e) {
            return CommonResult.defaultSuccess("Successful Operation.");
        }
    }






}
