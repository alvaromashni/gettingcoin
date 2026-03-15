package dev.mashni.gettingcoin.rates.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LatestRateDTO(
        String currency,
        BigDecimal rate,
        LocalDate date
) {}
