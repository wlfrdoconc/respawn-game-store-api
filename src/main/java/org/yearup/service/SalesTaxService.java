package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.UsState;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Estimates sales tax from where an order ships to
@Service
public class SalesTaxService {

    // Military addresses and U.S. territories. We have no state rate for these.
    private static final String NO_STATE_TAX =
            "(00[6-9]|09[0-8]|340|96[2-6]|969).*";

    // The ZIP code alone decides the rate
    public BigDecimal estimate(BigDecimal amount, String zip) {

        UsState state = findState(zip.trim());

        BigDecimal taxPercent = state == null
                ? BigDecimal.ZERO : state.getTaxPercent();

        return amount
                .multiply(taxPercent)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    // Lets the store point out a likely typo before the order is placed
    public void requireMatch(String zip, String state) {

        UsState actual = findState(zip.trim());

        if (actual != null && !actual.isNamed(state)) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "ZIP code does not match the state");
        }
    }

    // Returns null for military addresses and territories
    private UsState findState(String zip) {

        if (!zip.matches("\\d{5}(-\\d{4})?")) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "ZIP code must have 5 digits");
        }

        if (zip.matches(NO_STATE_TAX)) {
            return null;
        }

        UsState state = UsState.fromZip(zip);

        if (state == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "ZIP code is not in any state");
        }

        return state;
    }
}
