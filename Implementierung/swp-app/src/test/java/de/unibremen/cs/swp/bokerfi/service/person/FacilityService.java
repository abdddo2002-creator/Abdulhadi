package de.unibremen.cs.swp.bokerfi.service.person;

import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.FacilityDTO;
import de.unibremen.cs.swp.bokerfi.dto.VersionedDTO;
import de.unibremen.cs.swp.bokerfi.mapper.FacilityMapper;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.service.FacilityService;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FacilityServiceTest {

    // ========== Tests für update() ==========

    @Test
    void update_shouldThrowException_whenFacilityDoesNotExist() {
        // Arrange
        FacilityRepository repository = mock(FacilityRepository.class);
        FacilityMapper mapper = mock(FacilityMapper.class);

        when(repository.findByUuid(1L)).thenReturn(Optional.empty());

        FacilityService service = new FacilityService(repository, mapper);
        FacilityCreateDTO dto = new FacilityCreateDTO("New Name");

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.update(1L, dto));

        verify(repository, times(1)).findByUuid(1L);
        verify(repository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void update_shouldUpdateAndReturnDTO_whenFacilityExists() {
        // Arrange
        FacilityRepository repository = mock(FacilityRepository.class);
        FacilityMapper mapper = mock(FacilityMapper.class);

        Facility existingFacility = new Facility();
        existingFacility.setUuid(1L);
        existingFacility.setName("Old Name");
        existingFacility.setVersion(1L);

        Facility savedFacility = new Facility();
        savedFacility.setUuid(1L);
        savedFacility.setName("New Name");
        savedFacility.setVersion(2L);

        FacilityDTO expectedDTO = new FacilityDTO("New Name", 1L);

        when(repository.findByUuid(1L)).thenReturn(Optional.of(existingFacility));
        when(repository.save(existingFacility)).thenReturn(savedFacility);
        when(mapper.toDto(savedFacility)).thenReturn(expectedDTO);

        FacilityService service = new FacilityService(repository, mapper);
        FacilityCreateDTO dto = new FacilityCreateDTO("New Name");

        // Act
        FacilityDTO result = service.update(1L, dto);

        // Assert
        assertNotNull(result);
        assertEquals("New Name", result.name());
        assertEquals(1L, result.uuid());
        assertEquals("New Name", existingFacility.getName());

        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).save(existingFacility);
        verify(mapper, times(1)).toDto(savedFacility);
    }

    // ========== Tests für findAll() (von BaseService geerbt) ==========

    @Test
    void findAll_shouldReturnEmptyList_whenNoFacilitiesExist() {
        // Arrange
        FacilityRepository repository = mock(FacilityRepository.class);
        FacilityMapper mapper = mock(FacilityMapper.class);

        when(repository.findAll()).thenReturn(List.of());
        when(mapper.toDtoList(anyList())).thenReturn(List.of());

        FacilityService service = new FacilityService(repository, mapper);

        // Act
        List<FacilityDTO> result = service.findAll();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toDtoList(anyList());
    }

    @Test
    void findAll_shouldReturnAllFacilities_whenFacilitiesExist() {
        // Arrange
        FacilityRepository repository = mock(FacilityRepository.class);
        FacilityMapper mapper = mock(FacilityMapper.class);

        Facility facility1 = new Facility();
        facility1.setUuid(1L);
        facility1.setName("Facility 1");

        Facility facility2 = new Facility();
        facility2.setUuid(2L);
        facility2.setName("Facility 2");

        List<Facility> facilities = Arrays.asList(facility1, facility2);

        FacilityDTO dto1 = new FacilityDTO("Facility 1", 1L);
        FacilityDTO dto2 = new FacilityDTO("Facility 2", 2L);
        List<FacilityDTO> dtos = Arrays.asList(dto1, dto2);

        when(repository.findAll()).thenReturn(facilities);
        when(mapper.toDtoList(facilities)).thenReturn(dtos);

        FacilityService service = new FacilityService(repository, mapper);

        // Act
        List<FacilityDTO> result = service.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Facility 1", result.get(0).name());
        assertEquals("Facility 2", result.get(1).name());

        verify(repository, times(1)).findAll();
        verify(mapper, times(1)).toDtoList(facilities);
    }

    // ========== Tests für findByUuid() (von BaseService geerbt) ==========

    @Test
    void findByUuid_shouldThrowException_whenFacilityDoesNotExist() {
        // Arrange
        FacilityRepository repository = mock(FacilityRepository.class);
        FacilityMapper mapper = mock(FacilityMapper.class);

        when(repository.findByUuid(1L)).thenReturn(Optional.empty());

        FacilityService service = new FacilityService(repository, mapper);

        // Act + Assert
        assertThrows(BokerfiException.class,
                () -> service.findByUuid(1L));

        verify(repository, times(1)).findByUuid(1L);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByUuid_shouldReturnVersionedDTO_whenFacilityExists() {
        // Arrange
        FacilityRepository repository = mock(FacilityRepository.class);
        FacilityMapper mapper = mock(FacilityMapper.class);

        Facility facility = new Facility();
        facility.setUuid(1L);
        facility.setName("Test Facility");
        facility.setVersion(5L);

        FacilityDTO dto = new FacilityDTO("Test Facility", 1L);

        when(repository.findByUuid(1L)).thenReturn(Optional.of(facility));
        when(mapper.toDto(facility)).thenReturn(dto);

        FacilityService service = new FacilityService(repository, mapper);

        // Act
        VersionedDTO<FacilityDTO> result = service.findByUuid(1L);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getDto());
        assertEquals("Test Facility", result.getDto().name());
        assertEquals(1L, result.getDto().uuid());
        assertEquals(5L, result.getVersion());

        verify(repository, times(1)).findByUuid(1L);
        verify(mapper, times(1)).toDto(facility);
    }

    // ========== Tests für delete() (von BaseService geerbt) ==========

    @Test
    void delete_shouldDoNothing_whenFacilityDoesNotExist() {
        // Arrange
        FacilityRepository repository = mock(FacilityRepository.class);
        FacilityMapper mapper = mock(FacilityMapper.class);

        when(repository.findByUuid(1L)).thenReturn(Optional.empty());

        FacilityService service = new FacilityService(repository, mapper);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, never()).delete(any());
    }

    @Test
    void delete_shouldDeleteFacility_whenFacilityExists() {
        // Arrange
        FacilityRepository repository = mock(FacilityRepository.class);
        FacilityMapper mapper = mock(FacilityMapper.class);

        Facility facility = new Facility();
        facility.setUuid(1L);
        facility.setName("Test Facility");

        when(repository.findByUuid(1L)).thenReturn(Optional.of(facility));

        FacilityService service = new FacilityService(repository, mapper);

        // Act
        service.delete(1L);

        // Assert
        verify(repository, times(1)).findByUuid(1L);
        verify(repository, times(1)).delete(facility);
    }
}
