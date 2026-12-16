package com.intelliknow.dto;

public record UsageTotal(String provider, long answers, long inputTokens, long outputTokens) {
}
