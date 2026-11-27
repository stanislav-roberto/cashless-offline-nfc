package com.cashlessoffline.core;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MoneyTest {

    @Test
    public void formatsCents() {
        assertEquals("€ 12,50", Money.format(1250));
        assertEquals("€ 0,05", Money.format(5));
        assertEquals("€ 0,00", Money.format(0));
        assertEquals("€ 150,00", Money.format(15000));
    }

    @Test
    public void parsesItalianAndEnglishDecimals() {
        assertEquals(1250, Money.parse("12,50"));
        assertEquals(1250, Money.parse("12.5"));
        assertEquals(2000, Money.parse(" 20 "));
        assertEquals(450, Money.parse("4,50"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsThreeDecimals() {
        Money.parse("1,005");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsText() {
        Money.parse("abc");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsZero() {
        Money.parse("0");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNegative() {
        Money.parse("-3");
    }
}
