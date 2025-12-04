package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Person;
import java.util.List;

// PUBLIC: Damit der Controller es sehen kann
public interface PersonService {
    void register(Person person);
    List<Person> getAll();
}