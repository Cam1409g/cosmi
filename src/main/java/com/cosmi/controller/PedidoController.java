package com.cosmi.controller;

import com.cosmi.domain.Pedido;
import com.cosmi.service.PedidoService;
import com.cosmi.service.UsuarioService;
import org.springframework.security.core.Authentication;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoService pedidoService;
    private final MessageSource messageSource;
    private final UsuarioService usuarioService;

    @PostMapping("/confirmar")
    public String confirmar(Authentication authentication, RedirectAttributes redirectAttributes) {
        Integer idUsuario = usuarioService.getIdUsuario(authentication.getName());
        if (idUsuario == null) {
            return "redirect:/login";
        }
        String mensaje;
        try {
            Pedido pedido = pedidoService.realizarPedido(idUsuario);
            return "redirect:/pedido/confirmacion/" + pedido.getIdPedido();
        } catch (IllegalArgumentException e) {
            mensaje = "pedido.error.vacio";
        } catch (IllegalStateException e) {
            mensaje = "pedido.error.stock";
        } catch (Exception e) {
            mensaje = "pedido.error.general";
        }
        redirectAttributes.addFlashAttribute("error",
                messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/carrito";
    }

    @GetMapping("/confirmacion/{idPedido}")
    public String confirmacion(@PathVariable Integer idPedido, Authentication authentication, Model model) {
               Integer idUsuario = usuarioService.getIdUsuario(authentication.getName());
        if (idUsuario == null) {
            return "redirect:/login";
        }
        Pedido pedido = pedidoService.getPedido(idPedido);
        // Solo el dueno del pedido puede verlo
        if (pedido == null || !pedido.getUsuario().getIdUsuario().equals(idUsuario)) {
            return "redirect:/carrito";
        }
        model.addAttribute("pedido", pedido);
        return "pedido/confirmacion";
    }
}
