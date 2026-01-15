package de.unibremen.cs.swp.bokerfi.mapper;

import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import java.util.List;

public interface DTOMapper<E, D> {

    D toDto(E source);

    List<D> toDtoList(List<E> source);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    E toEntity(D dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    E applyUpdate(D source, @MappingTarget E target);
}