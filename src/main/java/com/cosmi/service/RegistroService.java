package com.cosmi.service;

import com.cosmi.domain.Usuario;
import jakarta.mail.MessagingException;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

@RequiredArgsConstructor
@Service
public class RegistroService {

    private final CorreoService correoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    //Este método se usa en el enlace del correo enviado...
    public Model activar(Model model, String correo, String clave) {
        Optional<Usuario> usuario = usuarioService.getUsuarioPorCorreoYContrasena(correo, clave);
        if (!usuario.isEmpty()) {  //Si estaba...
            model.addAttribute("usuario", usuario.get());
            model.addAttribute("clave", clave);
        } else { //hay que devolver error
            model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, LocaleContextHolder.getLocale()));
            model.addAttribute("mensaje", messageSource.getMessage("registro.activar.error", null, LocaleContextHolder.getLocale()));
            model.addAttribute("ok", false);
        }
        return model;
    }

    //Este método guarda la contraseña nueva y vuelve a activar el usuario
    public void activar(Usuario usuario, String clave) {
        Optional<Usuario> usuarioOpt = usuarioService.getUsuarioPorCorreoYContrasena(usuario.getCorreo(), clave);
        if (!usuarioOpt.isEmpty()) {
            Usuario existente = usuarioOpt.get();
            existente.setContrasena(usuario.getContrasena());
            existente.setActivo(true);
            usuarioService.save(existente, true);
        }
    }

    public Model recordarUsuario(Model model, Usuario usuario)
            throws MessagingException {
        String mensaje;
        Optional<Usuario> usuarioOpt = usuarioService.getUsuarioPorCorreo(usuario.getCorreo());
        if (!usuarioOpt.isEmpty()) {
            usuario = usuarioOpt.get();
            String clave = demeClave();
            usuario.setContrasena(clave);
            usuario.setActivo(false);
            usuarioService.save(usuario, false);
            enviaCorreoRecordar(usuario, clave);
            mensaje = String.format(messageSource.getMessage("registro.mensaje.recordar.ok", null, LocaleContextHolder.getLocale()), usuario.getCorreo());
            model.addAttribute("ok", true); //aviso verde
        } else {
            mensaje = String.format(messageSource.getMessage("registro.mensaje.correo.noexiste", null, LocaleContextHolder.getLocale()), usuario.getCorreo());
            model.addAttribute("ok", false); //aviso rojo
        }
        model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, LocaleContextHolder.getLocale()));
        model.addAttribute("mensaje", mensaje);
        return model;
    }

    private String demeClave() {
        String tira = "ABCDEFGHIJKLMNOPQRSTUXYZabcdefghijklmnopqrstuvwxyz0123456789";
        String clave = "";
        for (int i = 0; i < 40; i++) {
            clave += tira.charAt((int) (Math.random() * tira.length()));
        }
        return clave;
    }

    //Como le lee una informacion del application.properties
    @Value("${servidor.http}")
    private String servidor;

    private void enviaCorreoRecordar(Usuario usuario, String clave) throws MessagingException {
        String mensaje = messageSource.getMessage("registro.correo.recordar", null, LocaleContextHolder.getLocale());
        mensaje = String.format(mensaje, usuario.getNombre(), usuario.getApellidos(), servidor, usuario.getCorreo(), clave);
        String asunto = messageSource.getMessage("registro.mensaje.recordar", null, LocaleContextHolder.getLocale());
        correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, mensaje);
    }
}