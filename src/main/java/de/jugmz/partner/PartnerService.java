package de.jugmz.partner;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ApplicationScoped
public class PartnerService {

    private static final List<Partner> PARTNERS = List.of(
            new Partner("jax", "JAX", "https://www.jax.de", "jax.jpg"),
            new Partner("javaland", "JavaLand 2020", "https://www.javaland.eu/de/home/", "javaland.png"));

    /**
     * @return all partners in random order, so no partner is always shown first
     */
    public List<Partner> inRandomOrder() {
        List<Partner> partners = new ArrayList<>(PARTNERS);
        Collections.shuffle(partners);
        return partners;
    }
}
