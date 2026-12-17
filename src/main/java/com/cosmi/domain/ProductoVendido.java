package com.cosmi.domain;

import java.io.Serializable;
import lombok.Data;

// HU20: fila del reporte de productos más vendidos
@Data
public class ProductoVendido implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer idProducto;
    private String nombre;
    private int cantidad;
}
