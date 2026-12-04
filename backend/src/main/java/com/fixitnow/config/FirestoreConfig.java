package com.fixitnow.config;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Creates the Firestore client. The library reads GOOGLE_APPLICATION_CREDENTIALS
 * and FIRESTORE_EMULATOR_HOST from the environment by itself.
 */
@Configuration
public class FirestoreConfig {

    @Bean
    public Firestore firestore(@Value("${app.firestore.project-id}") String projectId) {
        FirestoreOptions.Builder options = FirestoreOptions.newBuilder();
        if (!projectId.isBlank()) {
            options.setProjectId(projectId);
        }
        return options.build().getService();
    }
}
