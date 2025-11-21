package org.example.eventos.mapper;


import org.example.eventos.dto.UsuariosDTO;
import org.example.eventos.entity.UsuariosEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuariosMapper {

    @Mapping(target = "password", ignore = true)
    UsuariosDTO userEntityToUserDTO(UsuariosEntity usuariosEntity);

    List<UsuariosDTO> userEntityToUserDTOs(List<UsuariosEntity> usuariosEntities);

    @Mapping(target = "password", ignore = true)
    UsuariosEntity userDTOToUserEntity(UsuariosDTO usuariosDTO);
}
