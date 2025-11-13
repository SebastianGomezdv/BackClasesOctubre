package com.example.EcomerceUribe.servicios;

import com.example.EcomerceUribe.modelos.Cliente;
import com.example.EcomerceUribe.modelos.DTOS.ClienteDTO;
import com.example.EcomerceUribe.modelos.mapas.IClienteMapa;
import com.example.EcomerceUribe.repositorios.IClienteRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class ClienteServicio {

    @Autowired
    private IClienteRepositorio repositorio;

    @Autowired
    private IClienteMapa mapa;

    // Se declaran las funciones para activar servicios de la API

    //1. ACTIVADO EL SERVICIO DE GUARDADO DE DATOS
    public ClienteDTO guardarCliente(Cliente datosCliente) {
        //Validacion de que la referencia de pago no esta vacia
        if (datosCliente.getReferenciaPago() == null ) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La referencia de pago es obligatoria"
            );
        }

        //Intentar guardar el cliente
        Cliente clienteQueGuardoElRepo=this.repositorio.save(datosCliente);
        if(clienteQueGuardoElRepo==null){
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al guardar el cliente en la base de datos"
            );
        }
        //Retornar el dto al controlador
        return this.mapa.convertir_cliente_a_clientedto(clienteQueGuardoElRepo);
    }

    //Buscar todos los clientes (Lista)
    public List<ClienteDTO> buscarTodosLosClientes(){
        List<Cliente> listaDeClientesConsultados=this.repositorio.findAll();
        return this.mapa.convertir_lista_a_listadtocliente(listaDeClientesConsultados);
    }

    //Buscar un cliente por el ID
    public ClienteDTO buscarClienteGenericoPorId(Integer id){
        Optional<Cliente> clienteQueEstoyBuscando=this.repositorio.findById(id);
        if(!clienteQueEstoyBuscando.isPresent()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontro ningun cliente con el id "+id+" suministrado"
            );
        }
        Cliente clienteEncontrado = clienteQueEstoyBuscando.get();
        return this.mapa.convertir_cliente_a_clientedto(clienteEncontrado);
    }

    //eliminar un cliente
    public void eliminarCliente(Integer id){
        Optional<Cliente> clienteQueEstoyBuscando=this.repositorio.findById(id);
        if(!clienteQueEstoyBuscando.isPresent()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontro ningun cliente con el id "+id+" suministrado"
            );
        }
        Cliente clienteEncontrado = clienteQueEstoyBuscando.get();
        try{
            this.repositorio.delete(clienteEncontrado);
        }catch(Exception error){
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo eliminar el cliente, "+error.getMessage()
            );
        }
    }

    // actualizar un cliente (direccion, calificacion, referenciaPago, departamento, ciudad)
    public ClienteDTO actualizarCliente(Integer id, Cliente datosCliente) {
        Optional<Cliente> clienteBuscado = this.repositorio.findById(id);

        // Validar que el cliente exista
        if (!clienteBuscado.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontró ningún cliente con el id " + id + " suministrado"
            );
        }

        Cliente clienteExistente = clienteBuscado.get();

        // validar si se intenta actualizar con una referencia de pago vacía
        if (datosCliente.getReferenciaPago() != null && datosCliente.getReferenciaPago().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La referencia de pago no puede estar vacía"
            );
        }

        //actualizar solo los campos permitidos
        if (datosCliente.getDireccion() != null) {
            clienteExistente.setDireccion(datosCliente.getDireccion());
        }

        if (datosCliente.getCalificacion() != null && datosCliente.getCalificacion() >= 0) {
            clienteExistente.setCalificacion(datosCliente.getCalificacion());
        }

        if (datosCliente.getReferenciaPago() != null) {
            clienteExistente.setReferenciaPago(datosCliente.getReferenciaPago());
        }

        if (datosCliente.getDepartamento() != null) {
            clienteExistente.setDepartamento(datosCliente.getDepartamento());
        }

        if (datosCliente.getCiudad() != null) {
            clienteExistente.setCiudad(datosCliente.getCiudad());
        }

        try {
            Cliente clienteActualizado = this.repositorio.save(clienteExistente);
            return this.mapa.convertir_cliente_a_clientedto(clienteActualizado);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al actualizar el cliente: " + e.getMessage()
            );
        }
    }
}
