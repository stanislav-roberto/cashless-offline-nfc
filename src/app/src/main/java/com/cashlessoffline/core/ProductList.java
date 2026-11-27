package com.cashlessoffline.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * FR-12: the products of a stand, written by the organizer one per line:
 * <pre>
 * Panino 4,50
 * Bibita 2,00
 * </pre>
 * The last word of each line is the price; everything before it is the name.
 * Lines that cannot be read are ignored.
 */
public final class ProductList {

    public static final int MAX_PRODUCTS = 8;

    public static final String DEFAULT_TEXT =
            "Panino 4,50\nPatatine 3,00\nBibita 2,00\nBirra 4,00\nCaffè 1,00\nDolce 2,50";

    public static final class Product {
        public final String name;
        public final int priceCents;

        public Product(String name, int priceCents) {
            this.name = name;
            this.priceCents = priceCents;
        }
    }

    private ProductList() {
    }

    public static List<Product> parse(String text) {
        List<Product> products = new ArrayList<>();
        if (text == null) {
            return products;
        }
        for (String raw : text.split("\\r?\\n")) {
            String line = raw.trim();
            int space = line.lastIndexOf(' ');
            if (space <= 0) {
                continue;
            }
            String name = line.substring(0, space).trim();
            String price = line.substring(space + 1).replace("€", "").trim();
            try {
                int cents = Money.parse(price);
                if (!name.isEmpty() && cents <= WristbandService.MAX_BALANCE_CENTS) {
                    products.add(new Product(name, cents));
                }
            } catch (IllegalArgumentException ignored) {
                // not a valid price: skip the line
            }
            if (products.size() == MAX_PRODUCTS) {
                break;
            }
        }
        return Collections.unmodifiableList(products);
    }
}
