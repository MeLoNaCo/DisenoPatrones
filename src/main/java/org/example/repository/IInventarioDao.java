package org.example.repository;

import org.example.entity.ItemInventario;
import java.util.List;

public interface IInventarioDao {
    List<ItemInventario> listarPorSucursal(long idSucursal);
    boolean ajustarStock(long idSucursal, long idProducto, int nuevoStock);
    boolean descontarStock(long idSucursal, long idProducto, int cantidad);
    boolean agregarStock(long idSucursal, long idProducto, int cantidad);
    int obtenerStock(long idSucursal, long idProducto);
}
