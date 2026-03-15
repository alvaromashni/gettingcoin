package dev.mashni.gettingcoin.rates;

import dev.mashni.gettingcoin.rates.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rates")
@RequiredArgsConstructor
public class ExchangeRateController {

    private final ExchangeRateService service;

    // GET /api/rates/latest
    @GetMapping("/latest")
    public ResponseEntity<List<LatestRateDTO>> getLatestRates() {
        return ResponseEntity.ok(service.getLatestRates());
    }

    // GET /api/rates/summary?currency=BRL
    @GetMapping("/summary")
    public ResponseEntity<SummaryDTO> getSummary(
            @RequestParam String currency
    ) {
        return ResponseEntity.ok(service.getSummary(currency));
    }

    // GET /api/rates/compare?from=USD&to=BRL
    @GetMapping("/compare")
    public ResponseEntity<List<ComparisonDTO>> compare(
            @RequestParam String from,
            @RequestParam String to
    ) {
        return ResponseEntity.ok(service.compare(from, to));
    }

    // GET /api/rates/variation?currency=EUR
    @GetMapping("/variation")
    public ResponseEntity<List<DailyVariationDTO>> getDailyVariation(
            @RequestParam String currency
    ) {
        return ResponseEntity.ok(service.getDailyVariation(currency));
    }
}