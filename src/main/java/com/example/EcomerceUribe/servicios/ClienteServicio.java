package com.example.EcomerceUribe.servicios;

import com.example.EcomerceUribe.modelos.Cliente;
import com.example.EcomerceUribe.modelos.DTOS.ClienteDTO;
import com.example.EcomerceUribe.modelos.mapas.IClienteMapa;
import com.example.EcomerceUribe.repositorios.IClienteRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
}
