package com.um.smartlibrary.data.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.SetOptions;
import com.um.smartlibrary.data.model.Student;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles Firebase Authentication (including email verification) and student profile persistence
 * in {@code users/{uid}}.
 */
public class AuthRepository {

    public interface AuthCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface StudentCallback {
        void onLoaded(Student student);
        void onError(String message);
    }

    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    public AuthRepository() {
        this.auth = FirebaseAuth.getInstance();
        this.db = FirebaseFirestore.getInstance();
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public boolean isSignedIn() {
        return auth.getCurrentUser() != null;
    }

    public boolean isEmailVerified() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null && user.isEmailVerified();
    }

    public void login(String email, String password, AuthCallback callback) {
        auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(result -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(
                        e.getMessage() != null ? e.getMessage() : "Sign in failed."
                ));
    }

    public void register(String fullName, String matricId, String email,
                         String faculty, String studyLevel, String password,
                         AuthCallback callback) {
        auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        callback.onError("Account created, but user session unavailable.");
                        return;
                    }
                    // Best-effort verification email to confirm ownership of @siswa.um.edu.my address.
                    user.sendEmailVerification();

                    String uid = user.getUid();
                    Student student = new Student(
                            uid,
                            matricId.trim().toUpperCase(),
                            fullName.trim(),
                            email.trim().toLowerCase(),
                            faculty.trim(),
                            studyLevel,
                            null
                    );
                    db.collection("users").document(uid)
                            .set(student)
                            .addOnSuccessListener(unused -> callback.onSuccess())
                            .addOnFailureListener(e -> callback.onError(
                                    "Profile save failed: " + e.getMessage()
                            ));
                })
                .addOnFailureListener(e -> callback.onError(
                        e.getMessage() != null ? e.getMessage() : "Registration failed."
                ));
    }

    public void sendEmailVerification(AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError("Not signed in.");
            return;
        }
        user.sendEmailVerification()
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(
                        e.getMessage() != null ? e.getMessage() : "Could not send verification email."
                ));
    }

    public void refreshAuthState(AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError("Not signed in.");
            return;
        }
        user.reload()
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void sendPasswordReset(String email, AuthCallback callback) {
        auth.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(
                        e.getMessage() != null ? e.getMessage() : "Could not send reset email."
                ));
    }

    public ListenerRegistration observeCurrentStudent(StudentCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError("Not signed in.");
            return null;
        }
        return db.collection("users").document(user.getUid())
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        callback.onError(error.getMessage());
                        return;
                    }
                    if (snapshot != null && snapshot.exists()) {
                        Student student = snapshot.toObject(Student.class);
                        if (student != null) {
                            callback.onLoaded(student);
                            return;
                        }
                    }
                    callback.onLoaded(buildFallbackStudent(user));
                });
    }

    public void updateProfile(String fullName, String faculty, String studyLevel, AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError("Not signed in.");
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName.trim());
        updates.put("faculty", faculty.trim());
        updates.put("studyLevel", studyLevel);

        db.collection("users").document(user.getUid())
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void signOut() {
        auth.signOut();
    }

    private Student buildFallbackStudent(FirebaseUser user) {
        String email = user.getEmail() != null ? user.getEmail() : "student@siswa.um.edu.my";
        return new Student(
                user.getUid(),
                user.getUid().substring(0, Math.min(8, user.getUid().length())).toUpperCase(),
                "UM Student",
                email,
                "FSKTM",
                "Undergraduate",
                null
        );
    }
}
