package com.cashlessoffline.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.cashlessoffline.core.ProductList.Product;

import java.util.List;

import org.junit.Test;

/** FR-08 (organizer PIN) and FR-12 (product list). */
public class PinAndProductsTest {

    @Test
    public void pinMustBe4to8Digits() {
        assertTrue(PinHasher.isValidPin("1234"));
        assertTrue(PinHasher.isValidPin("12345678"));
        assertFalse(PinHasher.isValidPin("123"));
        assertFalse(PinHasher.isValidPin("123456789"));
        assertFalse(PinHasher.isValidPin("12a4"));
        assertFalse(PinHasher.isValidPin(null));
    }

    @Test
    public void correctPinIsAcceptedWrongPinIsRefused() {
        String salt = PinHasher.newSalt();
        String hash = PinHasher.hash("2468", salt);
        assertTrue(PinHasher.verify("2468", salt, hash));
        assertFalse(PinHasher.verify("2469", salt, hash));
        assertFalse(PinHasher.verify(null, salt, hash));
    }

    @Test
    public void pinIsNotStoredInClearAndSaltChangesTheHash() {
        String hash1 = PinHasher.hash("2468", "salt-one");
        String hash2 = PinHasher.hash("2468", "salt-two");
        assertFalse(hash1.contains("2468"));
        assertNotEquals(hash1, hash2);
    }

    @Test
    public void productsAreParsedFromLines() {
        List<Product> products = ProductList.parse("Panino con speck 4,50\nBibita 2\n\nCaffè €1,00");
        assertEquals(3, products.size());
        assertEquals("Panino con speck", products.get(0).name);
        assertEquals(450, products.get(0).priceCents);
        assertEquals(200, products.get(1).priceCents);
        assertEquals(100, products.get(2).priceCents);
    }

    @Test
    public void badLinesAreIgnoredAndListIsLimited() {
        List<Product> products = ProductList.parse("NoPrice\nBirra abc\nAcqua 1,50");
        assertEquals(1, products.size());
        StringBuilder many = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            many.append("P").append(i).append(" 1\n");
        }
        assertEquals(ProductList.MAX_PRODUCTS, ProductList.parse(many.toString()).size());
    }

    @Test
    public void defaultProductsAreValid() {
        assertEquals(6, ProductList.parse(ProductList.DEFAULT_TEXT).size());
    }

    @Test
    public void uidIsShownInHex() {
        assertEquals("04A1FF", PinHasher.toHex(new byte[]{0x04, (byte) 0xA1, (byte) 0xFF}));
    }
}
