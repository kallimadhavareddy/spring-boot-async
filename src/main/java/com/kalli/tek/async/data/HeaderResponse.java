package com.kalli.tek.async.data;

import java.util.Map;

public record HeaderResponse(Map<String, String> args,
                             Map<String, String> headers,
                             String origin,
                             String url,
                             ErrorResponse error) {}
