package com.example.smartpark.utils;

import java.security.SecureRandom;

public class LicensePlateUtil {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String DASH = "-";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Integer PLATE_NUMBER_LENGTH = 10;

    /**
     * Generates a random license plate.
     *
     * @param length number of characters (excluding dashes)
     * @param addDash whether to include a dash in the middle
     * @return a license plate string
     */
    public static String generateLicensePlate(int length, boolean addDash) {
        if (length < 3) throw new IllegalArgumentException("Length must be >= 3");

        StringBuilder plate = new StringBuilder();

        for (int i = 0; i < length; i++) {
            char c = CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length()));
            plate.append(c);

            // Optionally insert a dash roughly in the middle
            if (addDash && i == length / 2 - 1) {
                plate.append(DASH);
            }
        }

        return plate.toString();
    }
}
