package com.example.EcomerceUribe.servicios;

import com.example.EcomerceUribe.modelos.DTOS.PedidoDTO;
import com.example.EcomerceUribe.modelos.Pedido;
import com.example.EcomerceUribe.modelos.mapas.IPedidoMapa;
import com.example.EcomerceUribe.repositorios.IPedidoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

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
        if (datosPedido.getFechaEntrega() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha del pedido es obligatoria"
            );
        }

        //Intentar guardar el pedido
        Pedido pedidoQueGuardoElRepo = this.repositorio.save(datosPedido);
        if (pedidoQueGuardoElRepo == null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al guardar el pedido en la base de datos"
            );
        }
        //Retornar el dto al controlador
        return this.mapa.convertir_pedido_a_pedidodto(pedidoQueGuardoElRepo);
    }

    //Buscar todos los pedidos (Lista)
    public List<PedidoDTO> buscarTodosLosPedidos() {
        List<Pedido> listaDePedidosConsultados = this.repositorio.findAll();
        return this.mapa.convertir_lista_a_listadtopedido(listaDePedidosConsultados);
    }

    //Buscar un pedido por el ID
    public PedidoDTO buscarPedidoGenericoPorId(Integer id) {
        Optional<Pedido> pedidoQueEstoyBuscando = this.repositorio.findById(id);
        if (!pedidoQueEstoyBuscando.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontro ningun pedido con el id " + id + " suministrado"
            );
        }
        Pedido pedidoEncontrado = pedidoQueEstoyBuscando.get();
        return this.mapa.convertir_pedido_a_pedidodto(pedidoEncontrado);
    }

    //eliminar un pedido
    public void eliminarPedido(Integer id) {
        Optional<Pedido> pedidoQueEstoyBuscando = this.repositorio.findById(id);
        if (!pedidoQueEstoyBuscando.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontro ningun pedido con el id " + id + " suministrado"
            );
        }
        Pedido pedidoEncontrado = pedidoQueEstoyBuscando.get();
        try {
            this.repositorio.delete(pedidoEncontrado);
        } catch (Exception error) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo eliminar el pedido, " + error.getMessage()
            );
        }
    }

    // Actualizar un pedido
    public PedidoDTO actualizarPedido(Integer id, Pedido datosPedido) {
        Optional<Pedido> pedidoBuscado = this.repositorio.findById(id);
        if (!pedidoBuscado.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontró ningún pedido con el id " + id + " suministrado"
            );
        }

        Pedido pedidoExistente = pedidoBuscado.get();

        // Validaciones opcionales
        if (datosPedido.getFechaEntrega() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha de entrega es obligatoria"
            );
        }

        // Actualizamos solo los campos permitidos
        pedidoExistente.setFechaEntrega(datosPedido.getFechaEntrega());
        pedidoExistente.setMontoTotal(datosPedido.getMontoTotal());
        pedidoExistente.setCostoEnvio(datosPedido.getCostoEnvio());

        // Guardamos los cambios
        Pedido pedidoActualizado = this.repositorio.save(pedidoExistente);

        // Retornamos el DTO actualizado
        return this.mapa.convertir_pedido_a_pedidodto(pedidoActualizado);
    }
}
