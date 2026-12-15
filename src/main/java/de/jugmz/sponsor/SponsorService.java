package de.jugmz.sponsor;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ApplicationScoped
public class SponsorService {

    private static final List<Sponsor> SPONSORS = List.of(
            new Sponsor("ilume", "ilum:e informatik ag", "https://www.ilume.de", "ilume.svg"),
            new Sponsor("qaware", "QAware", "https://www.qaware.de", "qaware.svg"),
            new Sponsor("lambdaschmiede", "lambdaschmiede GmbH", "https://www.lambdaschmiede.com", "lambdaschmiede.svg"));

    /**
     * @return all sponsors in random order, so no sponsor is always shown first
     */
    public List<Sponsor> inRandomOrder() {
        List<Sponsor> sponsors = new ArrayList<>(SPONSORS);
        Collections.shuffle(sponsors);
        return sponsors;
    }
}
