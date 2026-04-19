package com.example.tfg.model.Biblioteca.Atributos.producto;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "genero", schema = "tienda")
@NoArgsConstructor  // Agrega esto si no lo tienes
@AllArgsConstructor // Opcional
public class Genero {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nombre_genero", nullable = false, length = 50)
    private String nombreGenero;

}