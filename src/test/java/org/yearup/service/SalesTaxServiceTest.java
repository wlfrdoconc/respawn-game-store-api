package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SalesTaxServiceTest {

    private final SalesTaxService salesTaxService = new SalesTaxService();

    @ParameterizedTest
    @CsvSource({
            "95112,      CA,                   7.25",
            "95112-1234, california,           7.25",
            "10001,      New York,             4.00",
            "20001,      D.C.,                 6.00",
            "55401,      MN,                   6.88",
            "97201,      OR,                   0.00",
            // Border towns that share a prefix with another state
            "06390,      NY,                   4.00",
            "06511,      CT,                   6.35",
            "73960,      TX,                   6.25",
            "83414,      WY,                   4.00",
            // Military addresses and territories
            "09012,      AE,                   0.00",
            "34002,      AA,                   0.00",
            "96201,      AP,                   0.00",
            "00901,      PR,                   0.00"
    })
    void estimate_shouldUseTheStatesRate(
            String zip, String state, String expected) {

        assertEquals(new BigDecimal(expected),
                salesTaxService.estimate(new BigDecimal("100.00"), zip));

        assertDoesNotThrow(() -> salesTaxService.requireMatch(zip, state));
    }

    @Test
    void estimate_shouldRoundToTheNearestCent() {

        assertEquals(new BigDecimal("4.35"),
                salesTaxService.estimate(
                        new BigDecimal("59.99"), "95112"));
    }

    @ParameterizedTest
    @CsvSource({"75051, CA", "95112, TX", "12345, TX", "95112, Nowhere"})
    void requireMatch_shouldRejectAStateThatDoesNotMatch(
            String zip, String state) {

        assertRejected(() -> salesTaxService.requireMatch(zip, state));
    }

    @ParameterizedTest
    @ValueSource(strings = {"00000", "9511", "95A12", "951123"})
    void estimate_shouldRejectAnInvalidZipCode(String zip) {

        assertRejected(() -> salesTaxService.estimate(BigDecimal.TEN, zip));
    }

    private void assertRejected(Executable action) {

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, action);

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT,
                exception.getStatusCode());
    }
}
