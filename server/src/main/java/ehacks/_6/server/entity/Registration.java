package ehacks._6.server.entity;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "registrations")
public class Registration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "checked_in", nullable = false, columnDefinition = "BIT(1) DEFAULT 0")
    private Boolean checkedIn = false;

    @ManyToOne
    @JoinColumn(name = "shirt_size", nullable = false)
    private ShirtSize shirtSize;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "alt_name", nullable = true, length = 100)
    private String altName;

    @Column(name = "alt_profile_picture_url", length = 255)
    private String altProfilePictureUrl;

    @Column(name = "alt_color_foreground", length = 7)
    private String altColorForeground;

    @Column(name = "alt_color_background", length = 7)
    private String altColorBackground;
    @Column(name = "resume", nullable = false, length = 200)
    private String resume;

    @Column(name = "school", nullable = false, length = 100)
    private String school;

    @Column(name = "school_year", nullable = false, length = 10)
    private String schoolYear;

    @Column(name = "major", nullable = false, length = 100)
    private String major;

    @Column(name = "needs_transport", nullable = false, columnDefinition = "BIT(1) DEFAULT 0")
    private Boolean needsTransport = false;

    @Column(name = "public_list")
    private Boolean publicList;

    @Column(name = "allergies", length = 255)
    private String allergies;

    @Column(name = "profile_picture_url", length = 255)
    private String profilePictureUrl;
    @Column(name = "password_reset_token", nullable = true)
    private String passwordResetToken;
    @Column(name = "token_expiry", nullable = true)
    private Timestamp tokenExpiry;
    @Column(name = "privacy_public_name", nullable = false, columnDefinition = "BIT(1) DEFAULT 1")
    private Boolean privacyPublicName = true;
    @Column(name = "privacy_public_profile_picture", nullable = false, columnDefinition = "BIT(1) DEFAULT 1")
    private Boolean privacyPublicProfilePicture = true;
    @Column(name = "github_username", length = 50)
    private String githubUsername;

    public Registration() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Boolean getCheckedIn() {
        return checkedIn;
    }

    public void setCheckedIn(Boolean checkedIn) {
        this.checkedIn = checkedIn;
    }

    public ShirtSize getShirtSize() {
        return shirtSize;
    }

    public void setShirtSize(ShirtSize shirtSize) {
        this.shirtSize = shirtSize;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAltName() {
        return altName;
    }

    public void setAltName(String altName) {
        this.altName = altName;
    }

    public String getAltProfilePictureUrl() {
        return altProfilePictureUrl;
    }

    public void setAltProfilePictureUrl(String altProfilePictureUrl) {
        this.altProfilePictureUrl = altProfilePictureUrl;
    }

    public String getAltColorForeground() {
        return altColorForeground;
    }

    public void setAltColorForeground(String altColorForeground) {
        this.altColorForeground = altColorForeground;
    }

    public String getAltColorBackground() {
        return altColorBackground;
    }

    public void setAltColorBackground(String altColorBackground) {
        this.altColorBackground = altColorBackground;
    }

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public String getSchoolYear() {
        return schoolYear;
    }

    public void setSchoolYear(String schoolYear) {
        this.schoolYear = schoolYear;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public Boolean getNeedsTransport() {
        return needsTransport;
    }

    public void setNeedsTransport(Boolean needsTransport) {
        this.needsTransport = needsTransport;
    }

    public Boolean getPublicList() {
        return publicList;
    }

    public void setPublicList(Boolean publicList) {
        this.publicList = publicList;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public String getPasswordResetToken() {
        return passwordResetToken;
    }

    public Timestamp getTokenExpiry() {
        return tokenExpiry;
    }

    public void setTokenExpiry(Timestamp tokenExpiry) {
        this.tokenExpiry = tokenExpiry;
    }

    public void setPasswordResetToken(String passwordResetToken) {
        this.passwordResetToken = passwordResetToken;
    }

    public void generatePasswordResetToken() {
        String token = java.util.UUID.randomUUID().toString();
        this.setPasswordResetToken(token);
        // Set token expiry to 1 hour from now
        Timestamp expiry = new Timestamp(System.currentTimeMillis() + 3600 * 1000);
        this.setTokenExpiry(expiry);
    }

    public Boolean getPrivacyPublicName() {
        return privacyPublicName;
    }

    public void setPrivacyPublicName(Boolean privacyPublicName) {
        this.privacyPublicName = privacyPublicName;
    }

    public Boolean getPrivacyPublicProfilePicture() {
        return privacyPublicProfilePicture;
    }

    public void setPrivacyPublicProfilePicture(Boolean privacyPublicProfilePicture) {
        this.privacyPublicProfilePicture = privacyPublicProfilePicture;
    }

    public String getGithubUsername() {
        return githubUsername;
    }

    public void setGithubUsername(String githubUsername) {
        this.githubUsername = githubUsername;
    }
}