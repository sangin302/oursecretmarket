package com.a306.osm.global.aop;

public record TraceStatus(
        TraceId traceId,
        long startTime,
        String methodSignature) {
}
