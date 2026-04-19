package com.example.tfg.model.Biblioteca.Alias.Atributos;

import com.example.tfg.model.Biblioteca.Atributos.producto.Genero;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "genero_alias", schema = "tienda")
public class GeneroAlias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "genero_id", nullable = false)
    private Genero genero;

    @Column(name = "valor_bruto", nullable = false)
    private String valorBruto;

}