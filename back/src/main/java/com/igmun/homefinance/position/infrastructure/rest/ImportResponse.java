package com.igmun.homefinance.position.infrastructure.rest;

public record ImportResponse(
    String account,
    int importedCount,
    int skippedCount,
    String message
) {
}
