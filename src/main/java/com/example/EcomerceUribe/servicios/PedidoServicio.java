package com.example.EcomerceUribe.servicios;

import com.example.EcomerceUribe.modelos.DTOS.PedidoDTO;
import com.example.EcomerceUribe.modelos.Pedido;
import com.example.EcomerceUribe.modelos.mapas.IPedidoMapa;
import com.example.EcomerceUribe.repositorios.IPedidoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoServicio {

    @Autowired
    private IPedidoRepositorio repositorio;

    @Autowired
    private IPedidoMapa mapa;

    // Se declaran las funciones para activar servicios de la API

    //1. ACTIVADO EL SERVICIO DE GUARDADO DE DATOS
    public PedidoDTO guardarPedido(Pedido datosPedido) {
        //Validacion de que la fecha de entrega no esta vacia
        if (datosPedido.getFechaEntrega() == null ) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha del pedido es obligatoria"
            );
        }

        //Intentar guardar el pedido
        Pedido pedidoQueGuardoElRepo=this.repositorio.save(datosPedido);
        if(pedidoQueGuardoElRepo==null){
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al guardar el pedido en la base de datos"
            );
        }
        //Retornar el dto al controlador
        return this.mapa.convertir_pedido_a_pedidodto(pedidoQueGuardoElRepo);
    }
}
