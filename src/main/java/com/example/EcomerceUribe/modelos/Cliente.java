package com.example.EcomerceUribe.modelos;

import com.example.EcomerceUribe.ayudas.Departamento;
import jakarta.persistence.*;

@Entity
@Table (name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="direction",nullable = false, unique = false, length = 60)
    private String direccion;

    @Column(name="calification",nullable = false, unique = false, length = 50)
    private Double calificacion;

    @Column(name="pay_reference",nullable = false, unique = true, length = 30)
    private String referenciaPago;

    @Enumerated
    @Column(name="department",nullable = false, unique = false)
    private Departamento departamento;

    @Column(name="city",nullable = false, unique = false, length = 50)
    private String ciudad;

    public Cliente() {
    }

    public Cliente(Integer id, String direccion, Double calificacion, String referenciaPago, Departamento departamento, String ciudad) {
        this.id = id;
        this.direccion = direccion;
        this.calificacion = calificacion;
        this.referenciaPago = referenciaPago;
        this.departamento = departamento;
        this.ciudad = ciudad;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Double getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(Double calificacion) {
        this.calificacion = calificacion;
    }

    public String getReferenciaPago() {
        return referenciaPago;
    }

    public void setReferenciaPago(String referenciaPago) {
        this.referenciaPago = referenciaPago;
    }

    public Departamento getDepartamento() {
        return departamento;
    }

    public void setDepartamento(Departamento departamento) {
        this.departamento = departamento;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }
}
