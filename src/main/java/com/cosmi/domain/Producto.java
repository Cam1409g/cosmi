package com.cosmi.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;


@Entity
@Getter
@Setter
@Table(name = "producto")
public class Producto implements Serializable {

    private static final long serialVersionUID = 1L;


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @NotBlank
    private String nombre;

    @NotBlank
    private String marca;

    private String descripcion;

    private String ingredientes;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal precio;

    @Min(0)
    private int existencias;

    private String imagen;
    private String tipoPiel;
    private boolean activo = true;

    @ManyToOne
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;
}