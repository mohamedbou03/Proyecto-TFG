    package com.example.tfg.model.Albaran;

    import jakarta.persistence.*;
    import lombok.Getter;
    import lombok.Setter;

    import java.math.BigDecimal;

    @Getter
    @Setter
    @Entity
    @Table(name = "albaran_linea", schema = "tienda")
    public class AlbaranLinea {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer id;

        private Integer cantidadBruto;
        private String categoriaBruto;
        private String colorBruto;
        private String generoBruto;
        private String modeloBruto;
        private String referenciaBruto;
        private String subcategoriaBruto;
        private String tallaBruto;
        private BigDecimal confianza;

        //atributos para la normalizacion
        // AlbaranLinea.java
        @Column(name = "categoria")
        private String categoria; // normalizado

        @Column(name = "subcategoria")
        private String subcategoria;

        @Column(name = "genero")
        private String genero;

        @Column(name = "talla")
        private String talla;

        @Column(name = "color")
        private String color;

        @Column(name = "modelo")
        private String modelo;

        @Column(name = "referencia")
        private String referencia;

        @Column (name = "cantidad")
        private Integer cantidad;



        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "id_albaranBruto") // FK hacia Albaran
        private Albaran albaran;

        @Column(name = "tipoEntidadOriginal")
        private String tipoEntidadOriginal;

        @Column (name = "mensaje_error")
        private String mensajeError;

        @Column (name = "error_normalizacion")
        private boolean errorNormalizacion = false;

        private boolean nuevoValor = false;


    }



