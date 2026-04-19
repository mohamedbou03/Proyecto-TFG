package com.example.tfg.model.Bilbioteca.Alias.Atributos;

import com.example.tfg.model.Bilbioteca.Atributos.producto.Talla;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "talla_alias", schema = "tienda")
public class TallaAlias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "talla_id", nullable = false)
    private Talla talla;

    @Column(name = "valor_bruto", nullable = false)
    private String valorBruto;

}