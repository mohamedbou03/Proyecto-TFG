package com.example.tfg.model.Bilbioteca.Alias.Atributos;

import com.example.tfg.model.Bilbioteca.Atributos.producto.Color;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "color_alias", schema = "tienda")
public class ColorAlias {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "color_id", nullable = false)
    private Color color;

    @Column(name = "valor_bruto", nullable = false)
    private String valorBruto;



}