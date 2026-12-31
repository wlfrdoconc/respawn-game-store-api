package org.yearup.models;

import java.math.BigDecimal;
import java.util.Locale;

// Every state and D.C.: its name, its sales tax rate as a percentage, and the
// ranges of 3-digit ZIP code prefixes it uses, as first and last.
//
// Rates are state rates as of July 1, 2026, without city or county taxes:
// https://taxfoundation.org/data/all/state/2026-sales-tax-rates-midyear/
// ZIP code prefixes were worked out from https://download.geonames.org/export/zip/
public enum UsState {

    AL("Alabama", "4.00", 350, 369),
    AK("Alaska", "0.00", 995, 999),
    AZ("Arizona", "5.60", 850, 865),
    AR("Arkansas", "6.50", 716, 729),
    CA("California", "7.25", 900, 961),
    CO("Colorado", "2.90", 800, 816),
    CT("Connecticut", "6.35", 60, 69),
    DE("Delaware", "0.00", 197, 199),
    DC("District of Columbia", "6.00", 200, 200, 202, 205, 569, 569),
    FL("Florida", "6.00", 320, 339, 341, 349),
    GA("Georgia", "4.00", 300, 319, 398, 399),
    HI("Hawaii", "4.00", 967, 968),
    ID("Idaho", "6.00", 832, 838),
    IL("Illinois", "6.25", 600, 629),
    IN("Indiana", "7.00", 460, 479),
    IA("Iowa", "6.00", 500, 528),
    KS("Kansas", "6.50", 660, 679),
    KY("Kentucky", "6.00", 400, 427),
    LA("Louisiana", "5.00", 700, 714),
    ME("Maine", "5.50", 39, 49),
    MD("Maryland", "6.00", 206, 219),
    MA("Massachusetts", "6.25", 10, 27, 55, 55),
    MI("Michigan", "6.00", 480, 499),
    MN("Minnesota", "6.875", 550, 567),
    MS("Mississippi", "7.00", 386, 397),
    MO("Missouri", "4.225", 630, 658),
    MT("Montana", "0.00", 590, 599),
    NE("Nebraska", "5.50", 680, 693),
    NV("Nevada", "6.85", 889, 898),
    NH("New Hampshire", "0.00", 30, 38),
    NJ("New Jersey", "6.625", 70, 89),
    NM("New Mexico", "4.875", 870, 884),
    NY("New York", "4.00", 5, 5, 100, 149),
    NC("North Carolina", "4.75", 270, 289),
    ND("North Dakota", "5.00", 580, 588),
    OH("Ohio", "5.75", 430, 459),
    OK("Oklahoma", "4.50", 730, 731, 734, 749),
    OR("Oregon", "0.00", 970, 979),
    PA("Pennsylvania", "6.00", 150, 196),
    RI("Rhode Island", "7.00", 28, 29),
    SC("South Carolina", "6.00", 290, 299),
    SD("South Dakota", "4.20", 570, 577),
    TN("Tennessee", "7.00", 370, 385),
    TX("Texas", "6.25", 733, 733, 750, 799, 885, 885),
    UT("Utah", "6.10", 840, 847),
    VT("Vermont", "6.00", 50, 54, 56, 59),
    VA("Virginia", "5.30", 201, 201, 220, 246),
    WA("Washington", "6.50", 980, 994),
    WV("West Virginia", "6.00", 247, 268),
    WI("Wisconsin", "5.00", 530, 549),
    WY("Wyoming", "4.00", 820, 831);

    private final String fullName;
    private final BigDecimal taxPercent;
    private final int[] zipPrefixes;

    UsState(String fullName, String taxPercent, int... zipPrefixes) {
        this.fullName = fullName;
        this.taxPercent = new BigDecimal(taxPercent);
        this.zipPrefixes = zipPrefixes;
    }

    public BigDecimal getTaxPercent() {
        return taxPercent;
    }

    // Accepts "CA", "ca" and "California"
    public boolean isNamed(String text) {

        String typed = lettersOnly(text);

        return typed.equals(name()) || typed.equals(lettersOnly(fullName));
    }

    // Returns null if no state uses the ZIP code
    public static UsState fromZip(String zip) {

        // A few border towns share a prefix with the state next door
        switch (zip.substring(0, 5)) {
            case "06390": return NY;
            case "73960": return TX;
            case "83414": return WY;
            default: break;
        }

        int prefix = Integer.parseInt(zip.substring(0, 3));

        for (UsState state : values()) {
            for (int i = 0; i < state.zipPrefixes.length; i += 2) {

                if (prefix >= state.zipPrefixes[i]
                        && prefix <= state.zipPrefixes[i + 1]) {
                    return state;
                }
            }
        }

        return null;
    }

    private static String lettersOnly(String text) {
        return text.toUpperCase(Locale.ROOT).replaceAll("[^A-Z]", "");
    }
}
