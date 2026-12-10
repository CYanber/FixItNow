package com.fixitnow.repository;

import com.fixitnow.exception.ApiExceptions.ConflictException;
import com.fixitnow.model.Role;
import com.fixitnow.model.User;
import com.fixitnow.service.ServiceNames;
import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import org.springframework.stereotype.Repository;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

/**
 * User storage in Cloud Firestore.
 *
 * users/{id}          one document per account
 * userEmails/{email}  one document per email address. Firestore has no unique constraints,
 *                     so this collection is what stops two accounts sharing an email.
 */
@Repository
public class UserRepository {

    private final Firestore firestore;
    private final CollectionReference users;
    private final CollectionReference emails;

    public UserRepository(Firestore firestore) {
        this.firestore = firestore;
        this.users = firestore.collection("users");
        this.emails = firestore.collection("userEmails");
    }

    /** Saves a new account. Throws ConflictException if the email is already taken. */
    public User create(User user) {
        DocumentReference userRef = users.document();
        DocumentReference emailRef = emails.document(emailKey(user.getEmail()));
        Timestamp now = Timestamp.now();

        Map<String, Object> data = new HashMap<>();
        data.put("fullName", user.getFullName());
        data.put("email", user.getEmail());
        data.put("phone", user.getPhone());
        data.put("passwordHash", user.getPasswordHash());
        data.put("role", user.getRole().name());
        data.put("verified", user.isVerified());
        data.put("enabled", user.isEnabled());
        data.put("createdAt", now);
        data.put("services", user.getServices());
        data.put("rate", user.getRate());

        // Check and write in one transaction, so concurrent registrations cannot both succeed.
        boolean created = await(firestore.runTransaction(tx -> {
            if (tx.get(emailRef).get().exists()) {
                return false;
            }
            tx.create(emailRef, Map.<String, Object>of("userId", userRef.getId()));
            tx.create(userRef, data);
            return true;
        }));
        if (!created) {
            throw new ConflictException("An account with this email already exists");
        }

        user.setId(userRef.getId());
        user.setCreatedAt(toLocal(now));
        return user;
    }

    public void updateProfile(String id, String fullName, String phone, List<String> services, int rate) {
        Map<String, Object> data = new HashMap<>();
        data.put("fullName", fullName);
        data.put("phone", phone);
        data.put("services", services);
        data.put("rate", rate);
        await(users.document(id).update(data));
    }

    public List<User> findByRole(Role role) {
        return await(users.whereEqualTo("role", role.name()).get())
                .getDocuments().stream().map(this::toUser).toList();
    }

    public void markVerified(String id) {
        await(users.document(id).update("verified", true));
    }

    public Optional<User> findById(String id) {
        DocumentSnapshot doc = await(users.document(id).get());
        return doc.exists() ? Optional.of(toUser(doc)) : Optional.empty();
    }

    public Optional<User> findByEmail(String email) {
        return await(users.whereEqualTo("email", email).limit(1).get())
                .getDocuments().stream().findFirst().map(this::toUser);
    }

    public boolean existsByEmail(String email) {
        return await(emails.document(emailKey(email)).get()).exists();
    }

    public long count() {
        return count(users);
    }

    public long countByRole(Role role) {
        return count(users.whereEqualTo("role", role.name()));
    }

    public long countByRoleAndVerified(Role role, boolean verified) {
        return count(users.whereEqualTo("role", role.name()).whereEqualTo("verified", verified));
    }

    public List<User> findAllByOrderByCreatedAtDesc() {
        return await(users.orderBy("createdAt", Query.Direction.DESCENDING).get())
                .getDocuments().stream().map(this::toUser).toList();
    }

    private long count(Query query) {
        return await(query.count().get()).getCount();
    }

    private User toUser(DocumentSnapshot doc) {
        User user = new User();
        user.setId(doc.getId());
        user.setFullName(doc.getString("fullName"));
        user.setEmail(doc.getString("email"));
        user.setPhone(doc.getString("phone"));
        user.setPasswordHash(doc.getString("passwordHash"));
        user.setRole(Role.valueOf(doc.getString("role")));
        user.setVerified(Boolean.TRUE.equals(doc.getBoolean("verified")));
        user.setEnabled(Boolean.TRUE.equals(doc.getBoolean("enabled")));
        Timestamp createdAt = doc.getTimestamp("createdAt");
        user.setCreatedAt(createdAt == null ? null : toLocal(createdAt));
        Long rate = doc.getLong("rate");
        user.setRate(rate == null ? 0 : rate.intValue());
        if (doc.get("services") instanceof List<?> names) {
            user.setServices(names.stream().map(n -> ServiceNames.normalize(String.valueOf(n))).toList());
        }
        return user;
    }

    private static LocalDateTime toLocal(Timestamp timestamp) {
        return LocalDateTime.ofInstant(timestamp.toDate().toInstant(), ZoneId.systemDefault());
    }

    /** Document IDs cannot contain "/", which is legal in an email address. */
    private static String emailKey(String email) {
        return URLEncoder.encode(email, StandardCharsets.UTF_8);
    }

    private static <T> T await(ApiFuture<T> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for Firestore", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Firestore request failed", e.getCause());
        }
    }
}
