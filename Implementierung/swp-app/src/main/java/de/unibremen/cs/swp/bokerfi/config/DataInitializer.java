package de.unibremen.cs.swp.bokerfi.config;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonCreateDTO;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole; // WICHTIG: Dein Role Enum importieren
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.FacilityCreateService;
import de.unibremen.cs.swp.bokerfi.service.PersonCreateService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final PersonCreateService personCreateService;
    private final FacilityCreateService facilityCreateService;
    private final PersonRepository personRepository;
    private final FacilityRepository facilityRepository;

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
        createStaticUser("Admin", "User", "admin@test.de", "password", UserRole.ADMIN, 100L);
        createStaticUser("Manager", "User", "manager@test.de", "password", UserRole.MANAGER, 200L);
        createStaticUser("Employee", "User", "employee@test.de", "password", UserRole.USER, 300L);

        createStaticFacility();
    }

    private void createStaticUser(String first, String last, String email, String pwd, UserRole role, Long staticUuid) {
        // Nur erstellen, wenn noch nicht da
        if (personRepository.findByEmail(email).isEmpty()) {
            // 1. Normal anlegen (Passwort wird hier gehasht)
            PersonCreateDTO dto = new PersonCreateDTO(first, last, email, pwd);
            personCreateService.create(dto);

            // 2. Sofort wieder laden, um ID und Rolle zu erzwingen
            Optional<Person> optPerson = personRepository.findByEmail(email);
            if (optPerson.isPresent()) {
                Person p = optPerson.get();

                p.setUuid(staticUuid); // Feste ID setzen (z.B. 100)
                p.setRole(role);       // Rolle setzen (ADMIN, MANAGER, etc.)

                personRepository.save(p); // Update speichern

                System.out.println("User angelegt: " + email + " (ID: " + staticUuid + ", Rolle: " + role + ")");
            }
        }
    }

    private void createStaticFacility() {
        if (facilityRepository.count() == 0) {
            FacilityCreateDTO mzh = new FacilityCreateDTO("MZH 1380");
            facilityCreateService.create(mzh);

            List<Facility> facilities = facilityRepository.findAll();
            if (!facilities.isEmpty()) {
                Facility room = facilities.get(0);
                room.setUuid(1L); // Statische ID: 1
                facilityRepository.save(room);
                System.out.println("Raum wurde angelegt: MZH 1380 (ID: 1)");
            }
        }
    }
}
