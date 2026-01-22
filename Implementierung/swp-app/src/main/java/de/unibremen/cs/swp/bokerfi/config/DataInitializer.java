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

        // --- Person 1 erstellen ---
        // WICHTIG: Jetzt mit 4. Parameter für das Passwort ("start123")
        PersonCreateDTO p1 = new PersonCreateDTO(
                "Max",
                "Mustermann",
                "max@example.com",
                "start123"
        );

        // --- Person 2 erstellen ---
        PersonCreateDTO p2 = new PersonCreateDTO(
                "Erika",
                "Musterfrau",
                "erika@example.com",
                "start123"
        );

        // --- Übergabe an den Service ---
        // Der Service wird das Passwort ("start123") automatisch hashen,
        // da wir das im 'beforeSave' Hook so programmiert haben.
        personCreateService.create(p1);
        personCreateService.create(p2);
        //--- Übergabe an den Service ---


        // Hier rufen wir die Service-Methode createPerson() auf, um die Daten dauerhaft zu speichern.
        personCreateService.create(p1);
        personCreateService.create(p2);

        FacilityCreateDTO senatssaal = new FacilityCreateDTO("MZH 1380/1400");
        facilityCreateService.create(senatssaal);
    }
}
