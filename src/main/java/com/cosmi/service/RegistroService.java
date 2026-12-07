package com.cosmi.service;

import com.cosmi.domain.Usuario;
import jakarta.mail.MessagingException;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

@Service
@RequiredArgsConstructor
public class RegistroService {

    private final CorreoService correoService;
    private final UsuarioService usuarioService;
    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    public Model activar(Model model, String correo, String clave) {
        Optional<Usuario> usuario = usuarioService.getUsuarioPorCorreoYContrasena(correo, clave);
        if (!usuario.isEmpty()) { 
            model.addAttribute("usuario", usuario.get());
            model.addAttribute("clave", clave);
        } else { 
            model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, Locale.getDefault()));
            model.addAttribute("mensaje", messageSource.getMessage("registro.activar.error", null, Locale.getDefault()));
        }
        return model;
    }

    public void activar(Usuario usuario, String clave) {
        Optional<Usuario> usuarioOpt = usuarioService.getUsuarioPorCorreoYContrasena(usuario.getCorreo(), clave);
        if (!usuarioOpt.isEmpty() && usuario.getContrasena() != null && usuario.getContrasena().length() >= 6) {
            Usuario existente = usuarioOpt.get();
            existente.setContrasena(usuario.getContrasena());
            existente.setActivo(true);
            usuarioService.save(existente, true);
        }
    }

    public Model recordarUsuario(Model model, Usuario usuario)
            throws MessagingException {
        String mensaje = String.format(messageSource.getMessage("registro.mensaje.recordar.ok", null, Locale.getDefault()), usuario.getCorreo());
        Optional<Usuario> usuarioOpt = usuarioService.getUsuarioPorCorreo(usuario.getCorreo());
        if (!usuarioOpt.isEmpty() && !desactivadoPorAdministrador(usuarioOpt.get())) {
            usuario = usuarioOpt.get();
            String contrasenaAnterior = usuario.getContrasena();
            boolean activoAnterior = usuario.isActivo();
            String clave = demeClave();
            try {
                usuario.setContrasena(clave);
                usuario.setActivo(false);
                usuarioService.save(usuario, false);
                enviaCorreoRecordar(usuario, clave);
            } catch (MessagingException | MailException e) {
                usuario.setContrasena(contrasenaAnterior);
                usuario.setActivo(activoAnterior);
                usuarioService.save(usuario, false);
                mensaje = messageSource.getMessage("registro.nocorreo", null, Locale.getDefault());
            }
                } else {
            mensaje = messageSource.getMessage("registro.mensaje.correo.noexiste", null, Locale.getDefault());
        }
        model.addAttribute("titulo", messageSource.getMessage("registro.activar", null, Locale.getDefault()));
        model.addAttribute("mensaje", mensaje);
        return model;
    }

    //Un usuario desactivado por el administrador tiene su contraseña encriptada ($2...)
    //El que está esperando el enlace del correo tiene la clave temporal en su lugar
    private boolean desactivadoPorAdministrador(Usuario usuario) {
        return !usuario.isActivo()
                && usuario.getContrasena() != null
                && usuario.getContrasena().startsWith("$2");
    }

    private String demeClave() {
        String tira = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom azar = new SecureRandom();
        String clave = "";
        for (int i = 0; i < 40; i++) {
            clave += tira.charAt(azar.nextInt(tira.length()));
        }
        return clave;
    }

    private void enviaCorreoRecordar(Usuario usuario, String clave) throws MessagingException {
        String mensaje = messageSource.getMessage("registro.correo.recordar", null, Locale.getDefault());
        String apellidos = usuario.getApellidos() == null ? "" : usuario.getApellidos();
        mensaje = String.format(mensaje, usuario.getNombre(), apellidos, getServidor(), usuario.getCorreo(), clave);
        String asunto = messageSource.getMessage("registro.mensaje.recordar", null, Locale.getDefault());
        correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, mensaje);
    }

    private String getServidor() {
        String servidor = constanteService.demeValor("servidor.http");
        return servidor.isBlank() ? "http://localhost:8080" : servidor;
    }
}
