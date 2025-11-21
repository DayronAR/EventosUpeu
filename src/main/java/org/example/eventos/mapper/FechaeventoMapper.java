package org.example.eventos.mapper;

import org.example.eventos.dto.FechaeventoDTO;
import org.example.eventos.entity.FechaeventoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FechaeventoMapper {

    FechaeventoMapper INSTANCE = Mappers.getMapper(FechaeventoMapper.class);

    @Mapping(target = "eventoId", source = "evento.id")
    FechaeventoDTO fechaeventoEntityAFechaeventoDTO(FechaeventoEntity fechaeventoEntity);

    List<FechaeventoDTO> fechaeventoEntitiesAFechaeventoDTOs(List<FechaeventoEntity> fechaeventoEntity);

    @Mapping(target = "evento", ignore = true)
    FechaeventoEntity FechaeventoDTOAFechaeventoEntity(FechaeventoDTO fechaeventoDTO);
}
