package ehacks._6.server.dto.Register;

import com.fasterxml.jackson.annotation.JsonAlias;

public class RegisterRequest {
    private String resumeBase64;
    @JsonAlias("github_username")
    private String githubUsername;
    private String email;
    private String firstName;
    private String lastName;
    private String password;
    private String school;
    private Byte shirtSize;
    private String shirtSizeName;
    private String schoolYear;
    private String major;
    private Boolean needsTransport;
    private String allergies;
    private Boolean publicList;
    private String resume;

    public RegisterRequest(String email, String firstName, String lastName, String password, String school,
            Byte shirtSize, String shirtSizeName, String schoolYear, String major, Boolean needsTransport,
            String allergies,
            Boolean publicList, String resume, String resumeBase64, String githubUsername) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.school = school;
        this.shirtSize = shirtSize;
        this.shirtSizeName = shirtSizeName;
        this.schoolYear = schoolYear;
        this.major = major;
        this.needsTransport = needsTransport;
        this.allergies = allergies;
        this.publicList = publicList;
        this.resume = resume;
        this.resumeBase64 = resumeBase64;
        this.githubUsername = githubUsername;
    }

    public String getGithubUsername() {
        return githubUsername;
    }

    public void setGithubUsername(String githubUsername) {
        this.githubUsername = githubUsername;
    }

    public String getResumeBase64() {
        return resumeBase64;
    }

    public void setResumeBase64(String resumeBase64) {
        this.resumeBase64 = resumeBase64;
    }

    public Byte getShirtSize() {
        return shirtSize;
    }

    public void setShirtSize(Byte shirtSize) {
        this.shirtSize = shirtSize;
    }

    public String getShirtSizeName() {
        return shirtSizeName;
    }

    public void setShirtSizeName(String shirtSizeName) {
        this.shirtSizeName = shirtSizeName;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public Boolean getPublicList() {
        return publicList;
    }

    public void setPublicList(Boolean publicList) {
        this.publicList = publicList;
    }

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }
}
