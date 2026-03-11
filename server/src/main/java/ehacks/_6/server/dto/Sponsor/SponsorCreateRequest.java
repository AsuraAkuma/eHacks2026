package ehacks._6.server.dto.Sponsor;

public class SponsorCreateRequest {
    private String name;
    private String website;
    private String logoUrl;
    private Integer level;

    public SponsorCreateRequest(String name, String website, String logoUrl, Integer level) {
        this.name = name;
        this.website = website;
        this.logoUrl = logoUrl;
        this.level = level;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }
}
