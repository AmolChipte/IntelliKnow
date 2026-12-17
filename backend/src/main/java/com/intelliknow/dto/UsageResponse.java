package com.intelliknow.dto;

public record UsageResponse(String provider, long answers, long inputTokens, long outputTokens) {
}
