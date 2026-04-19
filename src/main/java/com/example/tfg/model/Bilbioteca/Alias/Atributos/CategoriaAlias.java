package com.example.tfg.model.Bilbioteca.Alias.Atributos;

import com.example.tfg.model.Bilbioteca.Atributos.producto.Categoria;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "categoria_alias", schema = "tienda")
public class CategoriaAlias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(name = "valor_bruto", nullable = false)
    private String valorBruto;

}