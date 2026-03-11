package ehacks._6.server.dto.Register;

import com.fasterxml.jackson.annotation.JsonAlias;

public class RegisterUpdateRequest {
    private String resumeBase64;
    private String shirtSizeName;

    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String school;
    private String shirtSize;
    private String schoolYear;
    private String major;
    private Boolean needsTransport;
    private String allergies;
    private String resume;
    private String profilePictureUrl;
    @JsonAlias("github_username")
    private String githubUsername;
    private Boolean privacyPublicName;
    private Boolean privacyPublicProfilePicture;

    public String getGithubUsername() {
        return githubUsername;
    }

    public void setGithubUsername(String githubUsername) {
        this.githubUsername = githubUsername;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public String getResumeBase64() {
        return resumeBase64;
    }

    public void setResumeBase64(String resumeBase64) {
        this.resumeBase64 = resumeBase64;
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

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public String getShirtSize() {
        return shirtSize;
    }

    public void setShirtSize(String shirtSize) {
        this.shirtSize = shirtSize;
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

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }

    public String getShirtSizeName() {
        return shirtSizeName;
    }

    public void setShirtSizeName(String shirtSizeName) {
        this.shirtSizeName = shirtSizeName;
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
}
