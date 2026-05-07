package com.example.tfg.model.Biblioteca.Alias.Albaran;

import com.example.tfg.model.Biblioteca.Atributos.albaran.Proveedor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "proveedor_alias", schema = "tienda")
public class ProveedorAlias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    @Column(name = "valor_bruto", nullable = false)
    private String valorBruto;

}