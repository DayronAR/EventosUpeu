package org.example.eventos.mapper;

import org.example.eventos.dto.InscripcionesDTO;
import org.example.eventos.entity.InscripcionesEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InscripcionesMapper {

    @Mapping(target = "eventoId", source = "evento.id")
    @Mapping(target = "usuarioId", source = "usuario.id")
    @Mapping(target = "confirmadoPorId", source = "confirmadoPor.id")
    @Mapping(target = "pagoId", source = "pago.id")
    InscripcionesDTO inscripcionEntityToInscripcionDTO(InscripcionesEntity inscripcionesEntity);

    List<InscripcionesDTO> inscripcionEntityToInscripcionDTOs(List<InscripcionesEntity> inscripcionesEntities);

    @Mapping(target = "evento", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    @Mapping(target = "confirmadoPor", ignore = true)
    @Mapping(target = "asistencias", ignore = true)
    @Mapping(target = "pago", ignore = true)
    InscripcionesEntity inscripcionDTOToInscripcionEntity(InscripcionesDTO inscripcionesDTO);


}
