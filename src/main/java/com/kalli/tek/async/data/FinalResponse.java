package com.kalli.tek.async.data;

import lombok.Data;

@Data
public class FinalResponse {
    User user;
    HeaderResponse headerResponse;
    ExchangeRateResponse exchangeRateResponse;
}
