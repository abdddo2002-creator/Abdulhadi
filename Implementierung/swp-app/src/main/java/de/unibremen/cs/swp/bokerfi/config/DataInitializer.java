package de.unibremen.cs.swp.bokerfi.config;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.service.FacilityCreateService;
import de.unibremen.cs.swp.bokerfi.service.PersonCreateService;
import de.unibremen.cs.swp.bokerfi.service.PersonService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final PersonCreateService personCreateService;

    private final FacilityCreateService facilityCreateService;

    public DataInitializer(PersonCreateService pPersonCreateService,FacilityCreateService facilityCreateService) {
        this.personCreateService = pPersonCreateService;
        this.facilityCreateService = facilityCreateService;

    }

    @Override
    public void run(String... args) {
        // Records werden kompakt mit 'new' initialisiert

        //Person 1 erstellen
        PersonCreateDTO p1 = new PersonCreateDTO("Max", "Mustermann", "max@example.com");
        //Person 2 erstellen
        PersonCreateDTO p2 = new PersonCreateDTO("Erika", "Musterfrau", "erika@example.com");
        // --- Übergabe an den Service ---

        // Hier rufen wir die Service-Methode createPerson() auf, um die Daten dauerhaft zu speichern.
        personCreateService.createPerson(p1);
        personCreateService.createPerson(p2);

        FacilityCreateDTO senatssaal = new FacilityCreateDTO("MZH 1380/1400");
        facilityCreateService.createFacility(senatssaal);
    }
}
