package com.kalli.tek.async.data;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Map;

public record ExchangeRateResponse(

        String provider,

        @JsonProperty("WARNING_UPGRADE_TO_V6")
        String warningUpgradeToV6,

        String terms,
        String base,
        String date,

        @JsonProperty("time_last_updated")
        long timeLastUpdated,

        Map<String, BigDecimal> rates,

        ErrorResponse error

){}
