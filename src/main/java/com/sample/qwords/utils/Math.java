package com.sample.qwords.utils;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utility class for mathematical operations.
 * This class demonstrates proper usage of modern Java APIs without deprecated methods.
 */
public class Math {
    // Use modern wrapper class constructors
    Boolean bool = Boolean.TRUE;
    Byte b = Byte.valueOf("1");
    Character c = Character.valueOf('c');
    Double d = Double.valueOf(1.0);
    Float f = Float.valueOf(1.1f);
    Long l = Long.valueOf(1);
    Short sh = Short.valueOf("12");
    short s3 = 3;
    Short sh3 = Short.valueOf(s3);
    Integer i = Integer.valueOf(1);

    /**
     * Demonstrates proper BigDecimal division operations using RoundingMode enum.
     */
    void divide() {
        BigDecimal bd = BigDecimal.valueOf(10);
        BigDecimal bd2 = BigDecimal.valueOf(2);
        
        // Use RoundingMode enum instead of deprecated constants
        bd.divide(bd2, RoundingMode.DOWN);
        bd.divide(bd2, 1, RoundingMode.CEILING);
        bd.setScale(2, RoundingMode.HALF_UP);
    }
}
