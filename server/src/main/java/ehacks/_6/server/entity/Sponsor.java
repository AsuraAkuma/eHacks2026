package ehacks._6.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sponsors")
public class Sponsor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sponsor_id")
    private Long sponsorId;

    @Column(name = "sponsor_name", nullable = false, length = 100)
    private String sponsorName;

    @Column(name = "sponsor_level", nullable = false)
    private Integer sponsorLevel;

    @Column(name = "sponsor_logo_url", length = 255)
    private String sponsorLogoUrl;

    @Column(name = "website_url", length = 255)
    private String websiteUrl;

    public Sponsor() {
    }

    // Getters and Setters
    public Long getSponsorId() {
        return sponsorId;
    }

    public void setSponsorId(Long sponsorId) {
        this.sponsorId = sponsorId;
    }

    public String getSponsorName() {
        return sponsorName;
    }

    public void setSponsorName(String sponsorName) {
        this.sponsorName = sponsorName;
    }

    public Integer getSponsorLevel() {
        return sponsorLevel;
    }

    public void setSponsorLevel(Integer sponsorLevel) {
        this.sponsorLevel = sponsorLevel;
    }

    public String getSponsorLogoUrl() {
        return sponsorLogoUrl;
    }

    public void setSponsorLogoUrl(String sponsorLogoUrl) {
        this.sponsorLogoUrl = sponsorLogoUrl;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }
}
