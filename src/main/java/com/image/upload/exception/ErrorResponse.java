package com.image.upload.exception;

import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class ErrorResponse {
    private String message;
    private int status;
    private LocalDate timestamp;
    private List<String> details;

    public ErrorResponse(String message, String detail, int status) {
        this.message = message;
        this.status = status;
        this.timestamp = LocalDate.now();
        this.details = new ArrayList<>();
        this.details.add(detail);
    }

    public ErrorResponse(String message, List<String> details, int status) {
        this.message = message;
        this.status = status;
        this.timestamp = LocalDate.now();
        this.details = details;
    }
}