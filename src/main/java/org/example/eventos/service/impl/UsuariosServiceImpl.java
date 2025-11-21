package org.example.eventos.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.eventos.dto.UsuariosDTO;
import org.example.eventos.entity.UsuariosEntity;
import org.example.eventos.mapper.UsuariosMapper;
import org.example.eventos.repository.UsuariosRepository;
import org.example.eventos.service.UsuariosService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuariosServiceImpl implements UsuariosService {

    private final UsuariosRepository usuariosRepository;
    private final UsuariosMapper usuariosMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UsuariosDTO> findAllUsers() {
        return usuariosMapper.userEntityToUserDTOs(usuariosRepository.findAll());
    }

    @Override
    public UsuariosDTO findUserById(Long id) {
        UsuariosEntity usuariosEntity = usuariosRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return usuariosMapper.userEntityToUserDTO(usuariosEntity);
    }

    @Override
    public UsuariosDTO createUser(UsuariosDTO usuariosDTO) {
        if (usuariosRepository.existsByEmailIgnoreCase(usuariosDTO.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo ya está registrado");
        }
        if (usuariosDTO.getPassword() == null || usuariosDTO.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
        }

        UsuariosEntity usuariosEntity = usuariosMapper.userDTOToUserEntity(usuariosDTO);
        usuariosEntity.setRol(usuariosDTO.getRol() == null ? "USER" : usuariosDTO.getRol());
        usuariosEntity.setActivo(usuariosDTO.isActivo());
        usuariosEntity.setPassword(passwordEncoder.encode(usuariosDTO.getPassword()));

        UsuariosEntity save = usuariosRepository.save(usuariosEntity);
        return usuariosMapper.userEntityToUserDTO(save);
    }

    @Override
    public UsuariosDTO updateUser(Long id, UsuariosDTO usuariosDTO) {
        UsuariosEntity usuariosEntity = usuariosRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (!usuariosEntity.getEmail().equalsIgnoreCase(usuariosDTO.getEmail())
                && usuariosRepository.existsByEmailIgnoreCase(usuariosDTO.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo ya está registrado");
        }

        usuariosEntity.setNombre(usuariosDTO.getNombre());
        usuariosEntity.setApellidos(usuariosDTO.getApellidos());
        usuariosEntity.setEmail(usuariosDTO.getEmail());
        usuariosEntity.setCodigoEstudiante(usuariosDTO.getCodigoEstudiante());
        usuariosEntity.setRol(usuariosDTO.getRol() == null ? usuariosEntity.getRol() : usuariosDTO.getRol());
        usuariosEntity.setActivo(usuariosDTO.isActivo());

        if (usuariosDTO.getPassword() != null && !usuariosDTO.getPassword().isBlank()) {
            usuariosEntity.setPassword(passwordEncoder.encode(usuariosDTO.getPassword()));
        }

        UsuariosEntity save = usuariosRepository.save(usuariosEntity);
        return usuariosMapper.userEntityToUserDTO(save);
    }

    @Override
    public void deleteUser(Long id) {
        if (!usuariosRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        usuariosRepository.deleteById(id);
    }
}
