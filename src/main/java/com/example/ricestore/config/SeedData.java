package com.example.ricestore.config;

import com.example.ricestore.model.RiceBag;
import com.example.ricestore.repository.RiceBagRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Loads a sample catalogue the first time the app starts against an empty table. */
@Component
public class SeedData implements ApplicationRunner {

    private final RiceBagRepository rice;

    public SeedData(RiceBagRepository rice) {
        this.rice = rice;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!rice.isEmpty()) return;
        List.of(
                new RiceBag("basmati-5", "Basmati Rice", "Long grain, aromatic, aged", 5, "549.00"),
                new RiceBag("basmati-10", "Basmati Rice", "Long grain, aromatic, aged", 10, "1049.00"),
                new RiceBag("sona-masoori-10", "Sona Masoori", "Light, everyday South Indian rice", 10, "620.00"),
                new RiceBag("sona-masoori-25", "Sona Masoori", "Light, everyday South Indian rice", 25, "1480.00"),
                new RiceBag("ponni-10", "Ponni Boiled Rice", "Parboiled, firm texture", 10, "560.00"),
                new RiceBag("brown-5", "Brown Rice", "Whole grain, high fibre", 5, "480.00")
        ).forEach(rice::save);
    }
}
