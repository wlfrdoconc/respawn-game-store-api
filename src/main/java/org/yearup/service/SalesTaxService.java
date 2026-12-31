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

    public BigDecimal estimate(BigDecimal amount, String zip, String state) {

        return amount
                .multiply(findTaxPercent(zip.trim(), state))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal findTaxPercent(String zip, String state) {

        if (!zip.matches("\\d{5}(-\\d{4})?")) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "ZIP code must have 5 digits");
        }

        if (zip.matches(NO_STATE_TAX)) {
            return BigDecimal.ZERO;
        }

        UsState actual = UsState.fromZip(zip);

        // Otherwise a wrong ZIP code would quietly charge another state's tax
        if (actual == null || !actual.isNamed(state)) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "ZIP code does not match the state");
        }

        return actual.getTaxPercent();
    }
}
