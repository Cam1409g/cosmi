package com.cosmi.controller;

import com.cosmi.domain.Item;
import com.cosmi.domain.Pedido;
import com.cosmi.domain.Usuario;
import com.cosmi.service.CarritoService;
import com.cosmi.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    // Muestra carrito
    @GetMapping("/carrito/listado")
    public String listado(HttpSession session, Model model) {
        List<Item> carrito = carritoService.obtenerCarrito(session);

        model.addAttribute("carritoItems", carrito);
        model.addAttribute("totalCarrito", carritoService.calcularTotal(carrito));

        return "carrito/listado";
    }

    // HU6 agregar al carrito
    @PostMapping("/carrito/agregar")
    public String agregar(@RequestParam("idProducto") Integer idProducto,
            @RequestParam(value = "cantidad", defaultValue = "1") int cantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "carrito.agregado";
        try {
            // 1. Obtener el carrito de la sesión
            List<Item> carrito = carritoService.obtenerCarrito(session);
            // 2. Agregar el producto
            carritoService.agregarProducto(carrito, idProducto, cantidad);
            // 3. Guardar el carrito actualizado en la sesión
            carritoService.guardarCarrito(session, carrito);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "carrito.error.argumento";
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "carrito.error.stock";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/carrito/listado";
    }

    //  HU7 eliminar :)
    @PostMapping("/carrito/eliminar/{idProducto}")
    public String eliminarItem(@PathVariable("idProducto") Integer idProducto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        List<Item> carrito = carritoService.obtenerCarrito(session);
        carritoService.eliminarItem(carrito, idProducto);
        carritoService.guardarCarrito(session, carrito);

        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("carrito.eliminado", null, LocaleContextHolder.getLocale()));
        return "redirect:/carrito/listado";
    }

    // HU7 actu
    @PostMapping("/carrito/actualizar")
    public String actualizarCantidad(@RequestParam("idProducto") Integer idProducto,
            @RequestParam("cantidad") int nuevaCantidad,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "carrito.actualizado";
        try {
            List<Item> carrito = carritoService.obtenerCarrito(session);
            carritoService.actualizarCantidad(carrito, idProducto, nuevaCantidad);
            carritoService.guardarCarrito(session, carrito);
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "carrito.error.stock";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/carrito/listado";
    }

    // HU8 procesar compra
    @GetMapping("/facturar/carrito")
    public String facturarCarrito(HttpSession session, RedirectAttributes redirectAttributes) {
        String mensaje;
        try {
            List<Item> carrito = carritoService.obtenerCarrito(session);

            // Obtención del usuario autenticado
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Usuario usuario = usuarioService.getUsuarioPorCorreo(auth.getName()).get();

            //La lógica transaccional ocurre en el servicio
            Pedido pedido = carritoService.procesarCompra(carrito, usuario);

            //Limpia el carrito de la sesión después de una compra exitosa
            carritoService.limpiarCarrito(session);

            //Redirige a Mis pedidos con el mensaje de gracias (HU10)
            String gracias = String.format(messageSource.getMessage("pedido.gracias", null, LocaleContextHolder.getLocale()), pedido.getIdPedido());
            redirectAttributes.addFlashAttribute("pedidoOk", gracias);
            return "redirect:/pedido/misPedidos";

        } catch (IllegalArgumentException e) {
            mensaje = "pedido.error.vacio";
        } catch (IllegalStateException e) {
            mensaje = "pedido.error.stock";
        } catch (Exception e) {
            mensaje = "pedido.error.general";
        }
        redirectAttributes.addFlashAttribute("error",
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/carrito/listado";
    }
}