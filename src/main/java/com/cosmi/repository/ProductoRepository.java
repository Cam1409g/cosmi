package com.cosmi.repository;

import com.cosmi.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    //Consulta derivada para recuperar solo los productos activos
    public List<Producto> findByActivoTrue();

    //Productos activos ordenados por existencias, los que tienen menos primero (inventario)
    public List<Producto> findByActivoTrueOrderByExistenciasAsc();

    //Consulta derivada para buscar productos activos que contengan el texto en su nombre
    public List<Producto> findByNombreContainingIgnoreCaseAndActivoTrueOrderByNombreAsc(String nombre);

    //HU5: consultas derivadas para los filtros, todas con un rango de precio ordenado ascendentemente
    public List<Producto> findByPrecioBetweenAndActivoTrueOrderByPrecioAsc(double precioInf, double precioSup);

    public List<Producto> findByCategoriaIdCategoriaAndPrecioBetweenAndActivoTrueOrderByPrecioAsc(Integer idCategoria, double precioInf, double precioSup);

    //HU5: el tipo de piel se busca dentro de una lista (el elegido y "todas")
    public List<Producto> findByTipoPielInAndPrecioBetweenAndActivoTrueOrderByPrecioAsc(List<String> tiposPiel, double precioInf, double precioSup);

    public List<Producto> findByCategoriaIdCategoriaAndTipoPielInAndPrecioBetweenAndActivoTrueOrderByPrecioAsc(Integer idCategoria, List<String> tiposPiel, double precioInf, double precioSup);

    //HU16: para saber si una categoría tiene productos activos
    public boolean existsByCategoriaIdCategoriaAndActivoTrue(Integer idCategoria);

    //HU3: búsqueda por nombre o marca (JPQL, como la consultaJPQL del profe)
    @Query(value = "SELECT p FROM Producto p WHERE p.activo = true AND "
            + "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR LOWER(p.marca) LIKE LOWER(CONCAT('%', :texto, '%'))) "
            + "ORDER BY p.nombre ASC")
    public List<Producto> consultaBusqueda(@Param("texto") String texto);

    //HU14: consulta JPQL con los productos activos y con existencias para el tipo de piel del cliente o para todo tipo de piel
    @Query(value = "SELECT p FROM Producto p WHERE (p.tipoPiel = :tipoPiel OR p.tipoPiel = 'todas') "
            + "AND p.activo = true AND p.existencias > 0 ORDER BY p.nombre ASC")
    public List<Producto> consultaRecomendados(@Param("tipoPiel") String tipoPiel);
}