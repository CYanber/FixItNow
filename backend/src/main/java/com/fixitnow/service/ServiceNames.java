package com.fixitnow.service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** Services are free text that providers add, so names are cleaned up to keep them consistent. */
public final class ServiceNames {

    public static final List<String> SUGGESTED = List.of("Plumbing", "Electrical", "Aircon", "Cleaning");
    public static final int MAX_PER_PROVIDER = 10;

    private ServiceNames() {
    }

    /** " air  CON " and "AIRCON" become "Air Con" and "Aircon": one spelling per service. */
    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        return Arrays.stream(raw.trim().split("\\s+"))
                .filter(w -> !w.isEmpty())
                .map(w -> w.substring(0, 1).toUpperCase() + w.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }

    /** 2-30 characters: letters, spaces, and & ' - only. */
    public static boolean isValid(String normalized) {
        return normalized.length() >= 2 && normalized.length() <= 30
                && normalized.matches("^[A-Za-z][A-Za-z &'-]*$");
    }
}
