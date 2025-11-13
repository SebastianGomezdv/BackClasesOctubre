package com.example.EcomerceUribe.servicios;

import com.example.EcomerceUribe.modelos.DTOS.UsuarioGenericoDTO;
import com.example.EcomerceUribe.modelos.Usuario;
import com.example.EcomerceUribe.modelos.mapas.IUsuarioMapa;
import com.example.EcomerceUribe.repositorios.IUsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServicio {

    @Autowired
    private IUsuarioRepositorio repositorio;

    @Autowired
    private IUsuarioMapa mapa;

    //Declaro funciones para activar los servicios disponible del API

    //1. ACTIVADO EL SERVICIO DE GUARDADO DE DATOS
    public UsuarioGenericoDTO guardarUsuariogenerico(Usuario datosUsuario){
        //LOGICA DE NEGOCIO
        //Validacion de correo duplicado
        if(this.repositorio.findByCorreo(datosUsuario.getCorreo()).isPresent()){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un usuario registrado con el correo ingresado"
            );
        }
        //Validacion de que el nombre no esta vacio
        if(datosUsuario.getNombres()==null || datosUsuario.getNombres().isBlank() ){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre del usuario es obligatorio"
            );

        }
        //validacion de que la contraseña es minima
        if(datosUsuario.getContraseña().length()<6){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 6 caracteres"
            );

        }
        //Intentar guardar el usuario
        Usuario usuarioQueGuardoElRepo=this.repositorio.save(datosUsuario);
        if(usuarioQueGuardoElRepo==null){
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al guardar el usuario en la base de datos"
            );
        }
        //Retornar el dto al controlador
        return this.mapa.convertir_usuario_a_usuariogenericodto(usuarioQueGuardoElRepo);
    }

    //Buscar todos usuarios (Lista)
    public List<UsuarioGenericoDTO> buscarTodosLosUsuarios(){
        List<Usuario> listaDeUsuariosConsultados=this.repositorio.findAll();
        return this.mapa.convertir_lista_a_listadtogenerico(listaDeUsuariosConsultados);
    }

    //Buscar Un usuario por ID
    public UsuarioGenericoDTO buscarUsuarioGenericoPorId(Integer id){
        Optional<Usuario> usuarioQueEstoyBuscando=this.repositorio.findById(id);
        if(!usuarioQueEstoyBuscando.isPresent()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontro ningun usuario con el id "+id+" suministrado"
            );
        }
        Usuario usuarioEncontrado = usuarioQueEstoyBuscando.get();
        return this.mapa.convertir_usuario_a_usuariogenericodto(usuarioEncontrado);
    }

    //eliminar usuario
    public void eliminarUsuario(Integer id){
        Optional<Usuario> usuarioQueEstoyBuscando=this.repositorio.findById(id);
        if(!usuarioQueEstoyBuscando.isPresent()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontro ningun usuario con el id "+id+" suministrado"
            );
        }
        Usuario usuarioEncontrado = usuarioQueEstoyBuscando.get();
        try{
            this.repositorio.delete(usuarioEncontrado);
        }catch(Exception error){
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo eliminar el usuario, "+error.getMessage()
            );
        }
    }

    //Actualizar usuario (estado y correo)
    public UsuarioGenericoDTO actualizarUsuario(Integer id, Usuario datosUsuario){
        Optional<Usuario> usuarioBuscado = this.repositorio.findById(id);
        if(!usuarioBuscado.isPresent()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontró ningún usuario con el id "+id+" suministrado"
            );
        }

        Usuario usuarioExistente = usuarioBuscado.get();

        // ✅ Validar y actualizar correo
        if(datosUsuario.getCorreo() != null && !datosUsuario.getCorreo().isBlank()){
            Optional<Usuario> usuarioConCorreo = this.repositorio.findByCorreo(datosUsuario.getCorreo());
            if(usuarioConCorreo.isPresent() && !usuarioConCorreo.get().getId().equals(id)){
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El correo ingresado ya está registrado por otro usuario"
                );
            }
            usuarioExistente.setCorreo(datosUsuario.getCorreo());
        }

        if(datosUsuario.getEstado() != null){
            usuarioExistente.setEstado(datosUsuario.getEstado());
        }

        try{
            Usuario usuarioActualizado = this.repositorio.save(usuarioExistente);
            return this.mapa.convertir_usuario_a_usuariogenericodto(usuarioActualizado);
        }catch(Exception e){
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al actualizar el usuario: " + e.getMessage()
            );
        }
    }
}
