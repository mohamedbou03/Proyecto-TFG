package com.example.tfg.model.Bilbioteca.Alias.Atributos;

import com.example.tfg.model.Bilbioteca.Atributos.producto.Subcategoria;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "subcategoria_alias", schema = "tienda")
public class SubcategoriaAlias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subcategoria_id", nullable = false)
    private Subcategoria subcategoria;

    @Column(name = "valor_bruto", nullable = false)
    private String valorBruto;

}