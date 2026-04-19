package com.example.tfg.model.Biblioteca.Atributos.producto;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "talla", schema = "tienda")
public class Talla {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nombre_talla", nullable = false, length = 50)
    private String nombreTalla;


    // Relación con Categoría (si todavía la quieres)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    public Talla() {} // Constructor vacío requerido por JPA

    public Talla(String talla) {
        this.nombreTalla = talla;
    }
}
