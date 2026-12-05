package com.company.fueltracker.dto;

public record FileUploadResponse(
        String url,
        String filename,
        String contentType,
        long sizeBytes
) {
}
