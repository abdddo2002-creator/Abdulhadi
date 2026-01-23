package de.unibremen.cs.swp.bokerfi.config;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.FacilityCreateService;
import de.unibremen.cs.swp.bokerfi.service.PersonCreateService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final PersonCreateService personCreateService;
    private final FacilityCreateService facilityCreateService;
    private final PersonRepository personRepository; // NEU: Zum Prüfen
    private final FacilityRepository facilityRepository; // NEU: Zum Prüfen

    public DataInitializer(PersonCreateService personCreateService,
                           FacilityCreateService facilityCreateService,
                           PersonRepository personRepository,
                           FacilityRepository facilityRepository) {
        this.personCreateService = personCreateService;
        this.facilityCreateService = facilityCreateService;
        this.personRepository = personRepository;
        this.facilityRepository = facilityRepository;
    }

    @Override
    public void run(String... args) {
        // 1. Max erstellen (nur wenn nicht existent)
        if (personRepository.findByEmail("max@example.com").isEmpty()) {
            PersonCreateDTO p1 = new PersonCreateDTO(
                    "Max", "Mustermann", "max@example.com", "start123");
            personCreateService.create(p1);
            System.out.println("Max wurde angelegt.");
        }

        // 2. Erika erstellen (nur wenn nicht existent)
        if (personRepository.findByEmail("erika@example.com").isEmpty()) {
            PersonCreateDTO p2 = new PersonCreateDTO(
                    "Erika", "Musterfrau", "erika@example.com", "start123");
            personCreateService.create(p2);
            System.out.println("Erika wurde angelegt.");
        }

        // 3. Raum erstellen (MIT STATISCHER ID!)
        if (facilityRepository.count() == 0) {
            // Erst normal anlegen
            FacilityCreateDTO mzh = new FacilityCreateDTO("MZH 1380");
            facilityCreateService.create(mzh);

            // JETZT DER TRICK: Wir holen den Raum und erzwingen die ID 1
            // Das löst alle JavaScript-Probleme, da "1" nicht gerundet wird.
            List<Facility> facilities = facilityRepository.findAll();
            if (!facilities.isEmpty()) {
                Facility room = facilities.get(0);
                room.setUuid(1L); // Statische ID: 1
                facilityRepository.save(room);
                System.out.println("Raum wurde angelegt und ID auf 1 gesetzt.");
            }
        }
    }
}
