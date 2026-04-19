package com.example.tfg.model.Biblioteca.Atributos.albaran;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "proveedor", schema = "tienda")
public class Proveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "nombre_proveedor", nullable = false)
    private String nombreProveedor;

}