package de.unibremen.cs.swp.bokerfi.service.person;


import de.unibremen.cs.swp.bokerfi.dto.FacilityCreateDTO;
import de.unibremen.cs.swp.bokerfi.dto.FacilityDTO;
import de.unibremen.cs.swp.bokerfi.mapper.FacilityCreateMapper;
import de.unibremen.cs.swp.bokerfi.mapper.FacilityMapper;
import de.unibremen.cs.swp.bokerfi.model.Facility;
import de.unibremen.cs.swp.bokerfi.persistence.FacilityRepository;
import de.unibremen.cs.swp.bokerfi.service.FacilityCreateService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class FacilityCreateServiceTest {

    @Test
    void testCreateFacility() {
        // Arrange
        FacilityRepository repository = mock(FacilityRepository.class);
        FacilityCreateMapper createMapper = mock(FacilityCreateMapper.class);
        FacilityMapper responseMapper = mock(FacilityMapper.class);

        FacilityCreateService service =
                new FacilityCreateService(repository, createMapper, responseMapper);

        FacilityCreateDTO createDTO = new FacilityCreateDTO("test");
        Facility facilityEntity = new Facility();
        Facility savedFacility = new Facility();
        FacilityDTO responseDTO = new FacilityDTO("test", 123);

        when(createMapper.toEntity(createDTO)).thenReturn(facilityEntity);
        when(repository.save(facilityEntity)).thenReturn(savedFacility);
        when(responseMapper.toDto(savedFacility)).thenReturn(responseDTO);

        // Act
        FacilityDTO result = service.create(createDTO);

        // Assert
        assertEquals(responseDTO, result);

        verify(createMapper, times(1)).toEntity(createDTO);
        verify(repository, times(1)).save(facilityEntity);
        verify(responseMapper, times(1)).toDto(savedFacility);
    }
}
