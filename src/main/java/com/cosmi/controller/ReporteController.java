package com.cosmi.controller;

import com.cosmi.service.ReporteService;
import java.time.LocalDate;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

// HU20. La ruta /admin/** ya exige el rol ADMIN en la tabla ruta
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/reportes")
public class ReporteController {

    private final ReporteService reporteService;
    private final MessageSource messageSource;

    // http://localhost:8080/admin/reportes?desde=2026-11-01&hasta=2026-11-30
    @GetMapping
    public String reportes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Model model) {
        // Por defecto: del primer día del mes hasta hoy
        if (hasta == null) {
            hasta = LocalDate.now();
        }
        if (desde == null) {
            desde = hasta.withDayOfMonth(1);
        }
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);

        if (desde.isAfter(hasta)) {
            model.addAttribute("error",
                    messageSource.getMessage("reporte.error.fechas", null, Locale.getDefault()));
            return "admin/reportes";
        }
        model.addAttribute("totalVendido", reporteService.totalVendido(desde, hasta));
        model.addAttribute("cantidadPedidos", reporteService.cantidadPedidos(desde, hasta));
        model.addAttribute("top", reporteService.top5Productos(desde, hasta));
        model.addAttribute("hayDatos", true);
        return "admin/reportes";
    }
}
