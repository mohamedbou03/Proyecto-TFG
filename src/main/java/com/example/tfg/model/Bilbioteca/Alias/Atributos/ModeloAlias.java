package com.example.tfg.model.Bilbioteca.Alias.Atributos;

import com.example.tfg.model.Bilbioteca.Atributos.producto.Modelo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "modelo_alias", schema = "tienda")
public class ModeloAlias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modelo_id", nullable = false)
    private Modelo modelo;

    @Column(name = "valor_bruto", nullable = false)
    private String valorBruto;

}