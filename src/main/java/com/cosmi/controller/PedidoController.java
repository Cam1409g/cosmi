package com.cosmi.controller;

import com.cosmi.domain.Pedido;
import com.cosmi.service.PedidoService;
import com.cosmi.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoService pedidoService;
    private final UsuarioService usuarioService;

    @GetMapping("/confirmacion/{idPedido}")
    public String confirmacion(@PathVariable Integer idPedido, Authentication authentication, Model model) {
        Integer idUsuario = usuarioService.getIdUsuario(authentication.getName());
        Pedido pedido = pedidoService.getPedido(idPedido);
        // Solo el dueño del pedido puede verlo
        if (pedido == null || !pedido.getUsuario().getIdUsuario().equals(idUsuario)) {
            return "redirect:/carrito/listado";
        }
        model.addAttribute("pedido", pedido);
        return "pedido/confirmacion";
    }
}