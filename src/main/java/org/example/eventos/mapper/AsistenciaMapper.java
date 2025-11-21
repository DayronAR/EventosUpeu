package org.example.eventos.mapper;

import org.example.eventos.dto.AsistenciaDTO;
import org.example.eventos.entity.AsistenciaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AsistenciaMapper {

    @Mapping(target = "inscripcionId", source = "inscripcion.id")
    @Mapping(target = "registradoPorId", source = "usuario.id")
    AsistenciaDTO asistenciaEntityAAsistenciaDTO(AsistenciaEntity asistenciaEntity);

    @Mapping(target = "inscripcionId", source = "inscripcion.id")
    @Mapping(target = "registradoPorId", source = "usuario.id")
    List<AsistenciaDTO> asistenciaEntitiesAAsistenciaDTOs(List<AsistenciaEntity> asistenciasEntity);

    @Mapping(target = "inscripcion", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    AsistenciaEntity AsistenciaDTOAAsistenciaEntity(AsistenciaDTO asistenciaDTO);

}