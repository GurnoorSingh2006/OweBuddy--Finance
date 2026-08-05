package com.owebuddy.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CurrencyService {
    private final RestTemplate restTemplate = new RestTemplate();
    private final Map<String, Double> ratesCache = new ConcurrentHashMap<>();
    private long lastFetchedTime = 0;
    
    // Cache for 1 hour (3600000 ms)
    private static final long CACHE_DURATION_MS = 3600000;

    public CurrencyService() {
        // Seed some fallback rates in case of offline runs or network issues
        ratesCache.put("USD", 1.0);
        ratesCache.put("EUR", 0.92);
        ratesCache.put("INR", 83.0);
        ratesCache.put("GBP", 0.79);
        ratesCache.put("CAD", 1.36);
        ratesCache.put("AUD", 1.51);
    }

    @SuppressWarnings("unchecked")
    public synchronized Map<String, Double> getRates() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastFetchedTime > CACHE_DURATION_MS) {
            try {
                String url = "https://api.frankfurter.app/latest?from=USD";
                Map<String, Object> response = restTemplate.getForObject(url, Map.class);
                if (response != null && response.containsKey("rates")) {
                    Map<String, Object> ratesMap = (Map<String, Object>) response.get("rates");
                    ratesCache.clear();
                    ratesCache.put("USD", 1.0);
                    for (Map.Entry<String, Object> entry : ratesMap.entrySet()) {
                        if (entry.getValue() instanceof Number) {
                            ratesCache.put(entry.getKey().toUpperCase(), ((Number) entry.getValue()).doubleValue());
                        }
                    }
                    lastFetchedTime = currentTime;
                    System.out.println("Live currency rates refreshed successfully from Frankfurter API");
                }
            } catch (Exception e) {
                System.err.println("Failed to fetch live currency rates from Frankfurter API: " + e.getMessage() + ". Using cached fallback rates.");
            }
        }
        return new HashMap<>(ratesCache);
    }

    public double getRate(String currency) {
        if (currency == null || currency.trim().isEmpty()) {
            return 1.0;
        }
        String currencyCode = currency.trim().toUpperCase();
        if ("USD".equals(currencyCode)) {
            return 1.0;
        }
        Map<String, Double> currentRates = getRates();
        return currentRates.getOrDefault(currencyCode, 1.0);
    }
}
