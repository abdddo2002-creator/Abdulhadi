package de.unibremen.cs.swp.bokerfi.config;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.FacilityCreateService;
import de.unibremen.cs.swp.bokerfi.service.PersonCreateService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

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

        // 3. Raum erstellen (nur wenn DB leer ist)
        if (facilityRepository.count() == 0) {
            FacilityCreateDTO mzh = new FacilityCreateDTO("MZH 1380");
            facilityCreateService.create(mzh);
            System.out.println("Raum wurde angelegt.");
        }
    }
}
