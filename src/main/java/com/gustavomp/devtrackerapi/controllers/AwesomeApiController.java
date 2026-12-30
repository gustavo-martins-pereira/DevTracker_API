package com.gustavomp.devtrackerapi.controllers;

import com.gustavomp.devtrackerapi.services.awesomeapi.CurrencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/awesomeapi/currency")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer-key")
public class AwesomeApiController {

    private final CurrencyService currencyService;

    @Operation(
            summary = "Get the USD/BRL exchange rate",
            description = "Returns the value of 1 US dollar in Brazilian reais, retrieved from AwesomeAPI."
    )
    @ApiResponse(responseCode = "200", description = "Current exchange rate")
    @ApiResponse(responseCode = "502", ref = "BadGateway")
    @GetMapping("/usd-brl")
    public BigDecimal getUsdBrlExchangeRate() {
        return currencyService.getUsdBrlExchangeRate();
    }

}
