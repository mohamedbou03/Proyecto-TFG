package com.example.tfg.model.Albaran;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "albaran", schema = "tienda")
public class Albaran {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDate fechaBruto;
    private String nAlbaranBruto;
    private String proveedorBruto;



    @Lob
    private String textoCompleto;

    @Column(precision = 5, scale = 2)
    private BigDecimal confianzaMedia;

    private Boolean procesado;

    private Instant fechaCreacion;

    @OneToMany(
            mappedBy = "albaran",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    @OrderBy("id ASC") // <-- ESTA ES LA ÚNICA LÍNEA QUE HAY QUE AÑADIR
    private List<AlbaranLinea> lineas = new ArrayList<>();
    @Column(name = "tipoEntidadOriginal")
    private String tipoEntidadOriginal;


    @Column(name = "fecha")
    private LocalDate fecha;

    @Column(name = "n_albaran", length = 50)
    private String nAlbaran;

    @Column(name = "proveedor", length = 100)
    private String proveedor;

    @PrePersist
    protected void onCreate() {
        if (this.procesado == null) this.procesado = false;
        if (this.fechaCreacion == null) this.fechaCreacion = Instant.now();
    }

    // Método auxiliar para añadir líneas
    public void addLinea(AlbaranLinea linea) {
        linea.setAlbaran(this);
        this.lineas.add(linea);
    }

    @Column(name = "direccion_albaran")
    private String direccionAlbaran;








}
