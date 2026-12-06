package com.cosmi.controller;

import com.cosmi.domain.Usuario;
import com.cosmi.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuario")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    // http://localhost:8080/usuario/perfil
    @GetMapping("/perfil")
    public String perfil() {
        //Se busca el id del usuario que inició sesión
        return "redirect:/usuario/modificar/" + usuarioService.getIdUsuarioActual();
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            // Redirige al formulario de modificación para mostrar errores
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error04", null, Locale.getDefault()));
            return "redirect:/usuario/modificar/" + usuario.getIdUsuario();
        }
        usuarioService.actualizarPerfil(usuario);
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("mensaje.actualizado",
                        null, Locale.getDefault()));
        return "redirect:/usuario/modificar/" + usuario.getIdUsuario();
    }

    @GetMapping("/modificar/{idUsuario}")
    public String modificar(@PathVariable("idUsuario") Integer idUsuario,
            Model model, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt = usuarioService.getUsuario(idUsuario);
        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("usuario.error01", null, Locale.getDefault()));
            return "redirect:/";
        }
        Usuario usuario = usuarioOpt.get();
        usuario.setContrasena("");
        model.addAttribute("usuario", usuario);
        return "/usuario/modifica";
    }
}
