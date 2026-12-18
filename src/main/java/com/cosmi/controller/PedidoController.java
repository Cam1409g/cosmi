package com.cosmi.controller;

import com.cosmi.domain.EstadoPedido;
import com.cosmi.domain.Pedido;
import com.cosmi.service.PedidoService;
import com.cosmi.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.context.i18n.LocaleContextHolder;

// Pedidos: listado, estado y cancelación (ADMIN) y "Mis pedidos" (CLIENTE).
@Controller
@RequiredArgsConstructor
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoService pedidoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    //HU18: listado de pedidos con filtro por estado y el detalle del pedido elegido
    // http://localhost:8080/pedido/listado?estado=PENDIENTE&id=5
    @GetMapping("/listado")
    public String listado(@RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) Integer id, Model model) {
        var pedidos = pedidoService.getPedidos(estado);
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("estadoFiltro", estado);
        //Si no se eligió un pedido, se muestra el primero de la lista
        Pedido seleccionado = null;
        if (id != null) {
            var pedidoOpt = pedidoService.getPedido(id);
            if (pedidoOpt.isPresent()) {
                seleccionado = pedidoOpt.get();
            }
        } else if (!pedidos.isEmpty()) {
            seleccionado = pedidos.get(0);
        }
        model.addAttribute("seleccionado", seleccionado);
        return "pedido/listado";
    }

    //HU18: cambia el pedido al estado que eligió la admin
    @PostMapping("/estado")
    public String cambiarEstado(@RequestParam Integer idPedido, @RequestParam EstadoPedido estado,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "pedido.actualizado";
        try {
            pedidoService.cambiarEstado(idPedido, estado);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "pedido.error.noExiste";
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "pedido.error.transicion";
        } catch (Exception e) {
            titulo = "error";
            mensaje = "pedido.error.general";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/pedido/listado?id=" + idPedido;
    }

    //HU18: cancela el pedido y devuelve las existencias
    @PostMapping("/cancelar")
    public String cancelar(@RequestParam Integer idPedido, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "pedido.cancelado";
        try {
            pedidoService.cancelar(idPedido);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "pedido.error.noExiste";
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "pedido.error.transicion";
        } catch (Exception e) {
            titulo = "error";
            mensaje = "pedido.error.general";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/pedido/listado?id=" + idPedido;
    }

    //HU9 y HU10: pedidos del cliente con su estado y detalle
    // http://localhost:8080/pedido/misPedidos
    @GetMapping("/misPedidos")
    public String misPedidos(Model model) {
        //Obtención del usuario autenticado
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Integer idUsuario = usuarioService.getIdUsuario(auth.getName());
        var pedidos = pedidoService.getPedidosUsuario(idUsuario);
        model.addAttribute("pedidos", pedidos);
        return "pedido/misPedidos";
    }
}