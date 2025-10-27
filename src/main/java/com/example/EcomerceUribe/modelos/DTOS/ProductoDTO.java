package com.example.EcomerceUribe.modelos.DTOS;

import com.example.EcomerceUribe.ayudas.CategoriaProducto;

public class ProductoDTO {
    private String nombre;
    private String fotografia;
    private String descripcion;
    private CategoriaProducto categoriaProducto;
    private Integer precioUnitario;
    private String marca;
    private Boolean aplicaDescuento;

    public ProductoDTO() {
    }

    public ProductoDTO(String nombre, String fotografia, String descripcion, CategoriaProducto categoriaProducto, Integer precioUnitario, String marca, Boolean aplicaDescuento) {
        this.nombre = nombre;
        this.fotografia = fotografia;
        this.descripcion = descripcion;
        this.categoriaProducto = categoriaProducto;
        this.precioUnitario = precioUnitario;
        this.marca = marca;
        this.aplicaDescuento = aplicaDescuento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getFotografia() {
        return fotografia;
    }

    public void setFotografia(String fotografia) {
        this.fotografia = fotografia;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public CategoriaProducto getCategoriaProducto() {
        return categoriaProducto;
    }

    public void setCategoriaProducto(CategoriaProducto categoriaProducto) {
        this.categoriaProducto = categoriaProducto;
    }

    public Integer getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(Integer precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public Boolean getAplicaDescuento() {
        return aplicaDescuento;
    }

    public void setAplicaDescuento(Boolean aplicaDescuento) {
        this.aplicaDescuento = aplicaDescuento;
    }
}

