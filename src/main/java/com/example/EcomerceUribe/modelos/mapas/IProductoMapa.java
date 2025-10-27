package com.example.EcomerceUribe.modelos.mapas;

import com.example.EcomerceUribe.modelos.DTOS.ProductoDTO;
import com.example.EcomerceUribe.modelos.Producto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IProductoMapa {

    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "fotografia", target = "fotografia")
    @Mapping(source = "descripcion", target = "descripcion")
    @Mapping(source = "categoriaProducto", target = "categoriaProducto")
    @Mapping(source = "precioUnitario", target = "precioUnitario")
    @Mapping(source = "marca", target = "marca")
    @Mapping(source = "aplicaDescuento", target = "aplicaDescuento")
    ProductoDTO convertir_producto_a_productodto(Producto producto);

    List<ProductoDTO> convertir_lista_a_listadtoproducto(List<Producto> lista);
}
