package com.cosmi.controller;

import com.cosmi.service.ReporteService;
import java.time.LocalDate;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

// HU20. La ruta /reporte/listado exige el rol ADMIN en la tabla ruta
@Controller
@RequiredArgsConstructor
@RequestMapping("/reporte")
public class ReporteController {

    private final ReporteService reporteService;
    private final MessageSource messageSource;

    // http://localhost:8080/reporte/listado?desde=2026-12-01&hasta=2026-12-31
    @GetMapping("/listado")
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
            model.addAttribute("errorFechas",
                    messageSource.getMessage("reporte.error.fechas", null, LocaleContextHolder.getLocale()));
            return "reporte/listado";
        }
        model.addAttribute("totalVendido", reporteService.totalVendido(desde, hasta));
        model.addAttribute("cantidadPedidos", reporteService.cantidadPedidos(desde, hasta));
        model.addAttribute("top", reporteService.top5Productos(desde, hasta));
        model.addAttribute("hayDatos", true);
        return "reporte/listado";
    }
}

