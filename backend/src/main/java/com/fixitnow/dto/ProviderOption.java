package com.fixitnow.dto;


import java.util.List;

/** What a customer may see about a provider before booking. averageRating is null until reviewed. */
public record ProviderOption(String id, String fullName, List<String> services, int rate,
                             Double averageRating, int reviewCount) {
}
