package com.example.tfg.model.Producto;

import com.example.tfg.model.Albaran.Stock;
import com.example.tfg.model.Biblioteca.Atributos.producto.Color;
import com.example.tfg.model.Biblioteca.Atributos.producto.Genero;
import com.example.tfg.model.Biblioteca.Atributos.producto.Talla;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "producto_variante",
        schema = "tienda",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_producto_variante_natural",
                        columnNames = {"id_producto", "color_id", "talla_id", "genero_id"}
                )
        }
)
@Getter
@Setter
public class ProductoVariante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "color_id", nullable = false)
    private Color color;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "talla_id", nullable = false)
    private Talla talla;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "genero_id", nullable = false)
    private Genero genero;

    @OneToOne(mappedBy = "productoVariante", cascade = CascadeType.ALL, orphanRemoval = true)
    private Stock stock;

    // MÉTODO HELPER: Muy importante para mantener la sincronización
    public void setStock(Stock stock) {
        if (stock == null) {
            if (this.stock != null) {
                this.stock.setProductoVariante(null);
            }
        } else {
            stock.setProductoVariante(this);
        }
        this.stock = stock;
    }

    @Column(name = "precio")
    private BigDecimal precio;

    @Column(name = "descuento")
    private Integer descuento;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;




}
