//package com.rahul.payflow.dto;
//
//import java.time.Instant;
//
//public record ErrorResponse(
//        String code,
//        String message,
//        Instant timestamp,
//        String path
//) {
//    public static ErrorResponse of(String code, String message, String path) {
//        return new ErrorResponse(code, message, Instant.now(), path);
//    }
//}


package com.rahul.payflow.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL) // a null field is not shown in the JSON
public record ErrorResponse(
        String code,
        String message,
        Instant timestamp,
        String path,
        List<FieldErrorResponse> fieldErrors
) {
    // Normal errors: no wrong fields to show
    public static ErrorResponse of(String code, String message, String path) {
        return new ErrorResponse(code, message, Instant.now(), path, null);
    }

    // Validation errors: with the list of wrong fields
    public static ErrorResponse of(String code, String message, String path, List<FieldErrorResponse> fieldErrors) {
        return new ErrorResponse(code, message, Instant.now(), path, fieldErrors);
    }
}