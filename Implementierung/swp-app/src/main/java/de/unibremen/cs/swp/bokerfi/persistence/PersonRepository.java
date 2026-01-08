package de.unibremen.cs.swp.bokerfi.persistence;

import de.unibremen.cs.swp.bokerfi.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
 public interface PersonRepository extends JpaRepository<Person, Long> {
        void deleteByUuid(Long uuid);
        Optional<Person> findByEmail(String email);
             Optional<Person> findByUuid(Long uuid);
         }


// Vorherige Implementierung
///**
// * Enthält alle im System bekannten Personen.
// * */
//private final List<Person> persons = new ArrayList<>();
//
///**
// 18 * Fügt die gegebene Person dem Datenbestand hinzu.
// 19 * <p>
// 20 * Hinweis: Das Argument wird nicht auf Plausibilität geprüft!
// 21 *
// 22 * @param person Die hinzuzufügende Person.
// 23 */
//public void save(final Person person) {persons.add(person);
//}
///**
// * Gibt eine Liste mit allen Personen im Datenbestand zurück.
//  *
//  * @return Die Liste mit allen Personen im Datenbestand.
// */
//         public List<Person> findAll() {return persons;}
//}


