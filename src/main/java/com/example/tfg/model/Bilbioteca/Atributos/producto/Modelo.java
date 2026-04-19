package com.example.tfg.model.Bilbioteca.Atributos.producto;

import com.example.tfg.model.Bilbioteca.Alias.Atributos.ModeloAlias;
import com.example.tfg.model.Producto.Producto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "modelo", schema = "tienda")
@NoArgsConstructor
public class Modelo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre_modelo", nullable = false)
    private String nombreModelo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;


    @OneToMany(mappedBy = "modelo")
    private Set<ModeloAlias> modeloAliases = new LinkedHashSet<>();

    @OneToMany(mappedBy = "modelo")
    private Set<Producto> productos = new LinkedHashSet<>();

}