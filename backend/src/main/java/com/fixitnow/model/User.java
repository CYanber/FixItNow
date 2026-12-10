package com.fixitnow.model;

import java.time.LocalDateTime;
import java.util.List;

/** Stored as a document in the Firestore "users" collection; the mapping is in UserRepository. */
public class User {

    private String id;
    private String fullName;
    private String email;
    private String phone;
    private String passwordHash;
    private Role role;
    /** Providers must be verified by an admin (SRS objective 6). Always true for customers/admins. */
    private boolean verified;
    private boolean enabled = true;
    private LocalDateTime createdAt;
    /** Services a provider offers. Empty for other roles. */
    private List<String> services = List.of();
    /** Provider price per visit in pesos. 0 means not set. */
    private int rate;

    public int getRate() { return rate; }
    public void setRate(int rate) { this.rate = rate; }
    public List<String> getServices() { return services; }
    public void setServices(List<String> services) { this.services = services; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
