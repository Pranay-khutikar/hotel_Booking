package com.example.hotelbookingapp;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * These tests validate the core logic of your Hotel App.
 */
public class ExampleUnitTest {

    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void hotelPriceCalculation_isCorrect() {
        int pricePerNight = 2500;
        int nights = 4;

        // Basic calculation for the booking
        int expectedTotal = 10000;
        int actualTotal = pricePerNight * nights;

        assertEquals("The total price calculation for 4 nights is wrong!", expectedTotal, actualTotal);
    }

    @Test
    public void taxCalculation_isCorrect() {
        double subtotal = 5000.0;
        double taxRate = 0.12; // 12% GST/Tax

        double expectedTax = 600.0;
        double actualTax = subtotal * taxRate;

        // When comparing doubles/floats, we use a 'delta' (0.001) for precision
        assertEquals(expectedTax, actualTax, 0.001);
    }
}