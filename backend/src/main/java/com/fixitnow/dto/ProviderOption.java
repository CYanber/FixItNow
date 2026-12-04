package com.fixitnow.dto;

import com.fixitnow.model.ServiceType;

import java.util.List;

/** What a customer may see about a provider before booking. */
public record ProviderOption(String id, String fullName, List<ServiceType> services) {
}
