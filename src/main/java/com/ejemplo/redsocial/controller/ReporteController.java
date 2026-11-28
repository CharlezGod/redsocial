package com.ejemplo.redsocial.controller;

import java.util.List;
import java.util.Locale;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ejemplo.redsocial.model.Mision;
import com.ejemplo.redsocial.model.Reporte;
import com.ejemplo.redsocial.repository.MisionRepository;
import com.ejemplo.redsocial.repository.ReporteRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteRepository reporteRepository;
    private final MisionRepository misionRepository;

    public ReporteController(ReporteRepository reporteRepository, MisionRepository misionRepository) {
        this.reporteRepository = reporteRepository;
        this.misionRepository = misionRepository;
    }

    @GetMapping
    public List<Reporte> listarReportes() {
        return reporteRepository.findAll();
    }

    /**
     * Regla de negocio en el servidor: todo reporte ciudadano genera una misión de
     * intervención en estado Pendiente. Así un ciudadano no necesita permisos para crear misiones.
     */
    @PostMapping
    @Transactional
    public Reporte crearReporte(@Valid @RequestBody Reporte reporte) {
        Reporte guardado = reporteRepository.save(reporte);

        String ubicacion = String.format(Locale.US, "Coord: %.3f, %.3f", guardado.getLat(), guardado.getLng());
        misionRepository.save(new Mision("Intervención: " + guardado.getDescripcion(),
                ubicacion, guardado.getAqi(), "Pendiente"));

        return guardado;
    }

    @DeleteMapping("/{id}")
    public void eliminarReporte(@PathVariable Long id) {
        reporteRepository.deleteById(id);
    }
}
