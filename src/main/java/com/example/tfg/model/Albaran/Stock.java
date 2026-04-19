package com.example.tfg.model.Albaran;

import com.example.tfg.model.Producto.ProductoVariante;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(name = "stock", schema = "tienda")
@Getter
@Setter
@NoArgsConstructor
public class Stock implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto_variante", nullable = false, unique = true)
    private ProductoVariante productoVariante;

    @Column(nullable = false)
    private Integer cantidad = 0;

    @Column(name = "stock_critico", nullable = false)
    private Integer stockCritico = 5; // Valor por defecto

}
