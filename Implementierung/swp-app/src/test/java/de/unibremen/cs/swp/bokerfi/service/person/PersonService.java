package de.unibremen.cs.swp.bokerfi.service.person;

import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.PersonMapper;
import de.unibremen.cs.swp.bokerfi.model.Person;
import de.unibremen.cs.swp.bokerfi.model.UserRole;
import de.unibremen.cs.swp.bokerfi.persistence.PersonRepository;
import de.unibremen.cs.swp.bokerfi.service.PersonService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PersonServiceTest {

    // ========== Tests für findByEmail() ==========

    @Test
    void findByEmail_shouldReturnEmpty_whenPersonDoesNotExist() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        when(repository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act
        Optional<PersonDTO> result = service.findByEmail("test@example.com");

        // Assert
        assertFalse(result.isPresent());
        verify(repository, times(1)).findByEmail("test@example.com");
        verifyNoInteractions(mapper);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void findByEmail_shouldReturnPersonDTO_whenPersonExists() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setEmail("test@example.com");
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setRole(UserRole.USER);

        PersonDTO dto = new PersonDTO("John", "Doe", "test@example.com", 1L, "USER");

        when(repository.findByEmail("test@example.com")).thenReturn(Optional.of(person));
        when(mapper.toDto(person)).thenReturn(dto);

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act
        Optional<PersonDTO> result = service.findByEmail("test@example.com");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("test@example.com", result.get().email());
        assertEquals("John", result.get().firstName());
        assertEquals("Doe", result.get().lastName());
        assertEquals(1L, result.get().uuid());
        assertEquals("USER", result.get().role());

        verify(repository, times(1)).findByEmail("test@example.com");
        verify(mapper, times(1)).toDto(person);
        verifyNoInteractions(passwordEncoder);
    }

    // ========== Tests für login() ==========

    @Test
    void login_shouldThrowException_whenPersonDoesNotExist() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        when(repository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.login("test@example.com", "password123"));

        verify(repository, times(1)).findByEmail("test@example.com");
        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(mapper);
    }

    @Test
    void login_shouldThrowException_whenPasswordIsIncorrect() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setEmail("test@example.com");
        person.setPasswordHash("$2a$10$hashedPassword");
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setRole(UserRole.USER);

        when(repository.findByEmail("test@example.com")).thenReturn(Optional.of(person));
        when(passwordEncoder.matches("wrongPassword", "$2a$10$hashedPassword")).thenReturn(false);

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.login("test@example.com", "wrongPassword"));

        verify(repository, times(1)).findByEmail("test@example.com");
        verify(passwordEncoder, times(1)).matches("wrongPassword", "$2a$10$hashedPassword");
        verifyNoInteractions(mapper);
    }

    @Test
    void login_shouldReturnPersonDTO_whenCredentialsAreCorrect() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setEmail("test@example.com");
        person.setPasswordHash("$2a$10$hashedPassword");
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setRole(UserRole.USER);

        PersonDTO dto = new PersonDTO("John", "Doe", "test@example.com", 1L, "USER");

        when(repository.findByEmail("test@example.com")).thenReturn(Optional.of(person));
        when(passwordEncoder.matches("correctPassword", "$2a$10$hashedPassword")).thenReturn(true);
        when(mapper.toDto(person)).thenReturn(dto);

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act
        PersonDTO result = service.login("test@example.com", "correctPassword");

        // Assert
        assertNotNull(result);
        assertEquals("test@example.com", result.email());
        assertEquals("John", result.firstName());
        assertEquals("Doe", result.lastName());
        assertEquals(1L, result.uuid());
        assertEquals("USER", result.role());

        verify(repository, times(1)).findByEmail("test@example.com");
        verify(passwordEncoder, times(1)).matches("correctPassword", "$2a$10$hashedPassword");
        verify(mapper, times(1)).toDto(person);
    }

    @Test
    void login_shouldReturnAdminDTO_whenAdminLogsIn() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person admin = new Person();
        admin.setUuid(99L);
        admin.setEmail("admin@example.com");
        admin.setPasswordHash("$2a$10$adminHashedPassword");
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setRole(UserRole.ADMIN);

        PersonDTO dto = new PersonDTO("Admin", "User", "admin@example.com", 99L, "ADMIN");

        when(repository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("adminPassword", "$2a$10$adminHashedPassword")).thenReturn(true);
        when(mapper.toDto(admin)).thenReturn(dto);

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act
        PersonDTO result = service.login("admin@example.com", "adminPassword");

        // Assert
        assertNotNull(result);
        assertEquals("admin@example.com", result.email());
        assertEquals("Admin", result.firstName());
        assertEquals("ADMIN", result.role());

        verify(repository, times(1)).findByEmail("admin@example.com");
        verify(passwordEncoder, times(1)).matches("adminPassword", "$2a$10$adminHashedPassword");
        verify(mapper, times(1)).toDto(admin);
    }

    // ========== Tests für findAll() (von BaseService geerbt) ==========

    @Test
    void findAll_shouldReturnEmptyList_whenNoPersonsExist() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        when(repository.findAll()).thenReturn(List.of());
        when(mapper.toDtoList(anyList())).thenReturn(List.of());

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act
        List<PersonDTO> result = service.findAll();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toDtoList(anyList());
    }

    @Test
    void findAll_shouldReturnAllPersons_whenPersonsExist() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person1 = new Person();
        person1.setUuid(1L);
        person1.setFirstName("John");
        person1.setLastName("Doe");
        person1.setEmail("john@example.com");
        person1.setRole(UserRole.USER);

        Person person2 = new Person();
        person2.setUuid(2L);
        person2.setFirstName("Jane");
        person2.setLastName("Smith");
        person2.setEmail("jane@example.com");
        person2.setRole(UserRole.ADMIN);

        List<Person> persons = Arrays.asList(person1, person2);

        PersonDTO dto1 = new PersonDTO("John", "Doe", "john@example.com", 1L, "USER");
        PersonDTO dto2 = new PersonDTO("Jane", "Smith", "jane@example.com", 2L, "ADMIN");
        List<PersonDTO> dtos = Arrays.asList(dto1, dto2);

        when(repository.findAll()).thenReturn(persons);
        when(mapper.toDtoList(persons)).thenReturn(dtos);

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act
        List<PersonDTO> result = service.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John", result.get(0).firstName());
        assertEquals("Jane", result.get(1).firstName());

        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toDtoList(persons);
    }

    // ========== Tests für findByUuid() (von BaseService geerbt) ==========

    @Test
    void findByUuid_shouldThrowException_whenPersonDoesNotExist() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        when(repository.findByUuid(1L)).thenReturn(Optional.empty());

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.findByUuid(1L));

        verify(repository, times(1)).findByUuid(1L);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByUuid_shouldReturnVersionedDTO_whenPersonExists() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setEmail("john@example.com");
        person.setRole(UserRole.USER);
        person.setVersion(3L);

        PersonDTO dto = new PersonDTO("John", "Doe", "john@example.com", 1L, "USER");

        when(repository.findByUuid(1L)).thenReturn(Optional.of(person));
        when(mapper.toDto(person)).thenReturn(dto);

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act
        VersionedDTO<PersonDTO> result = service.findByUuid(1L);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getDto());
        assertEquals("John", result.getDto().firstName());
        assertEquals("john@example.com", result.getDto().email());
        assertEquals(3L, result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(mapper, times(1)).toDto(person);
    }

    // ========== Tests für delete() (von BaseService geerbt) ==========

    @Test
    void delete_shouldDoNothing_whenPersonDoesNotExist() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        when(repository.findByUuid(1L)).thenReturn(Optional.empty());

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, never()).delete(any());
    }

    @Test
    void delete_shouldDeletePerson_whenPersonExists() {
        // Arrange
        PersonRepository repository = mock(PersonRepository.class);
        PersonMapper mapper = mock(PersonMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        Person person = new Person();
        person.setUuid(1L);
        person.setFirstName("John");
        person.setLastName("Doe");
        person.setEmail("john@example.com");

        when(repository.findByUuid(1L)).thenReturn(Optional.of(person));

        PersonService service = new PersonService(repository, mapper, passwordEncoder);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).delete(person);
    }
}
