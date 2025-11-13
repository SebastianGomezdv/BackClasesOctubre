package com.example.EcomerceUribe.servicios;

import com.example.EcomerceUribe.modelos.DTOS.EmpleadoDTO;
import com.example.EcomerceUribe.modelos.Empleado;
import com.example.EcomerceUribe.modelos.mapas.IEmpleadoMapa;
import com.example.EcomerceUribe.repositorios.IEmpleadoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class EmpleadoServicio {

    @Autowired
    private IEmpleadoRepositorio repositorio;

    @Autowired
    private IEmpleadoMapa mapa;

    // Se declaran las funciones para activar servicios de la API

    //1. ACTIVADO EL SERVICIO DE GUARDADO DE DATOS
    public EmpleadoDTO guardarEmpleado(Empleado datosEmpleado) {
        //Validacion de que el cargo no esta vacio
        if (datosEmpleado.getCargo() == null ) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El cargo del empleado es obligatorio"
            );
        }

        //Intentar guardar el empleado
        Empleado empleadoQueGuardoElRepo=this.repositorio.save(datosEmpleado);
        if(empleadoQueGuardoElRepo==null){
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al guardar el empleado en la base de datos"
            );
        }
        //Retornar el dto al controlador
        return this.mapa.convertir_empleado_a_empleadodto(empleadoQueGuardoElRepo);
    }

    //Buscar todos los empleados (Lista)
    public List<EmpleadoDTO> buscarTodosLosEmpleados(){
        List<Empleado> listaDeEmpleadosConsultados=this.repositorio.findAll();
        return this.mapa.convertir_lista_a_listadtoempleado(listaDeEmpleadosConsultados);
    }

    //Buscar un empleado por el ID
    public EmpleadoDTO buscarEmpleadoGenericoPorId(Integer id){
        Optional<Empleado> empleadoQueEstoyBuscando=this.repositorio.findById(id);
        if(!empleadoQueEstoyBuscando.isPresent()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontro ningun empleado con el id "+id+" suministrado"
            );
        }
        Empleado empleadoEncontrado = empleadoQueEstoyBuscando.get();
        return this.mapa.convertir_empleado_a_empleadodto(empleadoEncontrado);
    }

    //eliminar un empleado
    public void eliminarEmpleado(Integer id){
        Optional<Empleado> empleadoQueEstoyBuscando=this.repositorio.findById(id);
        if(!empleadoQueEstoyBuscando.isPresent()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontro ningun empleado con el id "+id+" suministrado"
            );
        }
        Empleado empleadoEncontrado = empleadoQueEstoyBuscando.get();
        try{
            this.repositorio.delete(empleadoEncontrado);
        }catch(Exception error){
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo eliminar el empleado, "+error.getMessage()
            );
        }
    }

    // Actualizar un empleado (cargo, salario, sede)
    public EmpleadoDTO actualizarEmpleado(Integer id, Empleado datosEmpleado) {
        Optional<Empleado> empleadoBuscado = this.repositorio.findById(id);
        if (!empleadoBuscado.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontró ningún empleado con el id " + id + " suministrado"
            );
        }

        Empleado empleadoExistente = empleadoBuscado.get();

        //Validación: verificar si el empleado está vinculado a un usuario
        if (empleadoExistente.getUsuario() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El empleado no está vinculado a ningún usuario. No se puede actualizar."
            );
        }

        //actualizar los campos permitidos
        if (datosEmpleado.getCargo() != null) {
            empleadoExistente.setCargo(datosEmpleado.getCargo());
        }

        if (datosEmpleado.getSalario() != null && datosEmpleado.getSalario() > 0) {
            empleadoExistente.setSalario(datosEmpleado.getSalario());
        }

        if (datosEmpleado.getSede() != null) {
            empleadoExistente.setSede(datosEmpleado.getSede());
        }

        try {
            Empleado empleadoActualizado = this.repositorio.save(empleadoExistente);
            return this.mapa.convertir_empleado_a_empleadodto(empleadoActualizado);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al actualizar el empleado: " + e.getMessage()
            );
        }
    }
}
