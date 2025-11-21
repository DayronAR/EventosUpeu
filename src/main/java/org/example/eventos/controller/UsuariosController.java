package org.example.eventos.controller;


import lombok.RequiredArgsConstructor;
import org.example.eventos.dto.UsuariosDTO;
import org.example.eventos.entity.UsuariosEntity;
import org.example.eventos.mapper.UsuariosMapper;
import org.example.eventos.repository.UsuariosRepository;
import org.example.eventos.service.UsuariosService;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class UsuariosController {

    private final UsuariosService usuariosService;
    private final UsuariosRepository usuariosRepository;
    private final UsuariosMapper usuariosMapper;

    @GetMapping
    public List<UsuariosDTO> getUsuarios(){
        return usuariosService.findAllUsers();
    }

    @GetMapping("/{id}")
    public UsuariosDTO getUsuarioById(@PathVariable Long id) {
        return usuariosService.findUserById(id);
    }

    @PostMapping
    public UsuariosDTO createUsuario(@RequestBody UsuariosDTO usuariosDTO) {
        return usuariosService.createUser(usuariosDTO);
    }

    @PutMapping("/{id}")
    public UsuariosDTO updateUsuario(@PathVariable Long id, @RequestBody UsuariosDTO usuariosDTO) {
        return usuariosService.updateUser(id, usuariosDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteUsuario(@PathVariable Long id) {
        usuariosService.deleteUser(id);
    }




    @GetMapping("/estudiantes")
    public List<UsuariosDTO> getEstudiantes() {

        return usuariosRepository.findByRol("ESTUDIANTE")
                .stream()
                .map(usuariosMapper::userEntityToUserDTO)
                .toList();
    }



    @GetMapping("/codigos")
    public List<String> getCodigosEstudiantes() {
        return usuariosRepository.findAll()
                .stream()
                .filter(u -> u.getRol() != null && u.getRol().equalsIgnoreCase("ESTUDIANTE"))
                .map(UsuariosEntity::getCodigoEstudiante)
                .filter(c -> c != null && !c.isBlank())
                .toList();
    }

}
