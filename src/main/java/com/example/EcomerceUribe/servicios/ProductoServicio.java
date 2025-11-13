package com.example.EcomerceUribe.servicios;

import com.example.EcomerceUribe.modelos.DTOS.ProductoDTO;
import com.example.EcomerceUribe.modelos.Producto;
import com.example.EcomerceUribe.modelos.mapas.IProductoMapa;
import com.example.EcomerceUribe.repositorios.IProductoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoServicio {

    @Autowired
    private IProductoRepositorio repositorio;

    @Autowired
    private IProductoMapa mapa;

    // Se declaran las funciones para activar servicios de la API

    //1. ACTIVADO EL SERVICIO DE GUARDADO DE DATOS
    public ProductoDTO guardarProducto(Producto datosProducto) {
        //Validacion de que el nombre no esta vacio
        if (datosProducto.getNombre() == null || datosProducto.getNombre().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre del producto es obligatorio"
            );
        }

        //Intentar guardar el producto
        Producto productoQueGuardoElRepo=this.repositorio.save(datosProducto);
        if(productoQueGuardoElRepo==null){
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al guardar el producto en la base de datos"
            );
        }
        //Retornar el dto al controlador
        return this.mapa.convertir_producto_a_productodto(productoQueGuardoElRepo);
    }

    //Buscar todos los productos (Lista)
    public List<ProductoDTO> buscarTodosLosProductos(){
        List<Producto> listaDeProductosConsultados=this.repositorio.findAll();
        return this.mapa.convertir_lista_a_listadtoproducto(listaDeProductosConsultados);
    }

    //Buscar un prodcuto por el ID
    public ProductoDTO buscarProductoGenericoPorId(Integer id){
        Optional<Producto> productoQueEstoyBuscando=this.repositorio.findById(id);
        if(!productoQueEstoyBuscando.isPresent()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontro ningun producto con el id "+id+" suministrado"
            );
        }
        Producto productoEncontrado = productoQueEstoyBuscando.get();
        return this.mapa.convertir_producto_a_productodto(productoEncontrado);
    }

    //eliminar un producto
    public void eliminarProducto(Integer id){
        Optional<Producto> productoQueEstoyBuscando=this.repositorio.findById(id);
        if(!productoQueEstoyBuscando.isPresent()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontro ningun producto con el id "+id+" suministrado"
            );
        }
        Producto productoEncontrado = productoQueEstoyBuscando.get();
        try{
            this.repositorio.delete(productoEncontrado);
        }catch(Exception error){
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo eliminar el producto, "+error.getMessage()
            );
        }
    }

    //Actualizar producto (precio y aplicaDescuento)
    public ProductoDTO actualizarProducto(Integer id, Producto datosProducto) {
        Optional<Producto> productoBuscado = this.repositorio.findById(id);
        if (!productoBuscado.isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontró ningún producto con el id " + id + " suministrado"
            );
        }

        Producto productoExistente = productoBuscado.get();

        //actualizar precio
        if (datosProducto.getPrecioUnitario() != null && datosProducto.getPrecioUnitario() > 0) {
            productoExistente.setPrecioUnitario(datosProducto.getPrecioUnitario());
        }

        //actualizar si aplica descuento
        productoExistente.setAplicaDescuento(datosProducto.isAplicaDescuento());

        try {
            Producto productoActualizado = this.repositorio.save(productoExistente);
            return this.mapa.convertir_producto_a_productodto(productoActualizado);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al actualizar el producto: " + e.getMessage()
            );
        }
    }
}
