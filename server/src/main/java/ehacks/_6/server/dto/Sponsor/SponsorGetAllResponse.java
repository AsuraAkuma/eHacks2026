package ehacks._6.server.dto.Sponsor;

import java.util.List;

import ehacks._6.server.entity.Sponsor;

public class SponsorGetAllResponse {
    private List<Sponsor> sponsors;

    public SponsorGetAllResponse(List<Sponsor> sponsors) {
        this.sponsors = sponsors;
    }

    public List<Sponsor> getSponsors() {
        return sponsors;
    }

    public void setSponsors(List<Sponsor> sponsors) {
        this.sponsors = sponsors;
    }
}