package ehacks._6.server.dto.Register;

import com.fasterxml.jackson.annotation.JsonProperty;

import ehacks._6.server.entity.Registration;

public class RegisterGetResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String school;
    private Byte shirtSizeId;
    private String shirtSizeName;
    private Short shirtSizeAmount;
    private String schoolYear;
    private String major;
    private Boolean needsTransport;
    private String allergies;
    private Boolean checkedIn;
    @JsonProperty("checked_in")
    private Boolean checkedInSnakeCase;
    private String resume;
    private String profilePictureUrl;
    private String altName;
    private String altProfilePictureUrl;
    private String altColorForeground;
    private String altColorBackground;
    private String githubUsername;
    private Boolean privacyPublicName;
    private Boolean privacyPublicProfilePicture;

    public RegisterGetResponse(Registration registration) {
        this.id = registration.getId();
        this.email = registration.getEmail();
        this.firstName = registration.getFirstName();
        this.lastName = registration.getLastName();
        this.school = registration.getSchool();
        this.shirtSizeId = registration.getShirtSize() != null ? registration.getShirtSize().getSizeId() : null;
        this.shirtSizeName = registration.getShirtSize() != null ? registration.getShirtSize().getSizeName() : null;
        this.shirtSizeAmount = registration.getShirtSize() != null ? registration.getShirtSize().getSizeAmount() : null;
        this.schoolYear = registration.getSchoolYear();
        this.major = registration.getMajor();
        this.needsTransport = registration.getNeedsTransport();
        this.allergies = registration.getAllergies();
        this.checkedIn = registration.getCheckedIn();
        this.checkedInSnakeCase = registration.getCheckedIn();
        this.resume = registration.getResume();
        this.profilePictureUrl = registration.getProfilePictureUrl();
        this.altName = registration.getAltName();
        this.altProfilePictureUrl = registration.getAltProfilePictureUrl();
        this.altColorForeground = registration.getAltColorForeground();
        this.altColorBackground = registration.getAltColorBackground();
        this.githubUsername = registration.getGithubUsername();
        this.privacyPublicName = registration.getPrivacyPublicName();
        this.privacyPublicProfilePicture = registration.getPrivacyPublicProfilePicture();
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getSchool() {
        return school;
    }

    public Byte getShirtSizeId() {
        return shirtSizeId;
    }

    public String getShirtSizeName() {
        return shirtSizeName;
    }

    public Short getShirtSizeAmount() {
        return shirtSizeAmount;
    }

    public String getSchoolYear() {
        return schoolYear;
    }

    public String getMajor() {
        return major;
    }

    public Boolean getNeedsTransport() {
        return needsTransport;
    }

    public String getAllergies() {
        return allergies;
    }

    public Boolean getCheckedIn() {
        return checkedIn;
    }

    @JsonProperty("checked_in")
    public Boolean getCheckedInSnakeCase() {
        return checkedInSnakeCase;
    }

    public String getResume() {
        return resume;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public String getAltName() {
        return altName;
    }

    public String getAltProfilePictureUrl() {
        return altProfilePictureUrl;
    }

    public String getAltColorForeground() {
        return altColorForeground;
    }

    public String getAltColorBackground() {
        return altColorBackground;
    }

    public String getGithubUsername() {
        return githubUsername;
    }

    public Boolean getPrivacyPublicName() {
        return privacyPublicName;
    }

    public Boolean getPrivacyPublicProfilePicture() {
        return privacyPublicProfilePicture;
    }
}