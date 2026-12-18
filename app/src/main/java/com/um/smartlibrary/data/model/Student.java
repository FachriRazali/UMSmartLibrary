package com.um.smartlibrary.data.model;

/**
 * Firestore document model for {@code users/{uid}}.
 */
public class Student {
    private String uid;
    private String userId;
    private String fullName;
    private String email;
    private String faculty;
    private String studyLevel;
    private String currentCheckInZone;
    private String currentCheckInZoneName;

    public Student() {
        // Required empty constructor for Firestore deserialization.
    }

    public Student(String uid, String userId, String fullName, String email,
                   String faculty, String studyLevel, String currentCheckInZone) {
        this.uid = uid;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.faculty = faculty;
        this.studyLevel = studyLevel;
        this.currentCheckInZone = currentCheckInZone;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }

    public String getStudyLevel() { return studyLevel; }
    public void setStudyLevel(String studyLevel) { this.studyLevel = studyLevel; }

    public String getCurrentCheckInZone() { return currentCheckInZone; }
    public void setCurrentCheckInZone(String currentCheckInZone) { this.currentCheckInZone = currentCheckInZone; }

    public String getCurrentCheckInZoneName() { return currentCheckInZoneName; }
    public void setCurrentCheckInZoneName(String currentCheckInZoneName) { this.currentCheckInZoneName = currentCheckInZoneName; }
}
