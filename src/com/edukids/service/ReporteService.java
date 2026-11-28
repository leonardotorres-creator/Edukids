package com.edukids.service;

import com.edukids.model.PerfilEstudiante;
import com.edukids.model.RegistroActividad;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ReporteService {

    // RF-6.1: Reporte consolidado por asignatura con filtro de fechas
    public String generarReporteConsolidado(PerfilEstudiante p, LocalDate desde, LocalDate hasta) {
        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("REPORTE CONSOLIDADO DE PROGRESO ESCOLAR\n");
        sb.append("Estudiante: ").append(p.getNombre()).append(" (").append(p.getId()).append(")\n");
        sb.append("Edad / Grado: ").append(p.getEdad()).append(" años | ").append(p.getGradoEscolar()).append("\n");
        sb.append("Período consultado: ").append(desde).append(" a ").append(hasta).append("\n");
        sb.append("Puntos acumulados: ").append(p.getPuntosTotales())
                .append(" | Nivel: ").append(p.getNivelDificultad())
                .append(" | Cosmético activo: ").append(p.getCosmeticoAplicado()).append("\n");
        sb.append("============================================================\n");

        List<RegistroActividad> filtrados = p.getHistorial().stream()
                .filter(r -> !r.getFecha().isBefore(desde) && !r.getFecha().isAfter(hasta))
                .toList();

        List<String> asignaturas = List.of("MATEMATICAS", "ESCRITURA", "HABITOS");
        Map<String, Double> precisionPorArea = new LinkedHashMap<>();

        for (String area : asignaturas) {
            List<RegistroActividad> sub = filtrados.stream()
                    .filter(r -> area.equals(r.getAsignatura()))
                    .toList();
            int total = sub.size();
            long correctas = sub.stream().filter(RegistroActividad::isCorrecta).count();
            int pts = sub.stream().mapToInt(RegistroActividad::getPuntosObtenidos).sum();
            double prec = total == 0 ? 0.0 : (correctas * 100.0) / total;
            precisionPorArea.put(area, prec);

            sb.append(String.format("- %-12s | Ejercicios: %2d | Aciertos: %2d | Precisión: %5.1f%% | Puntos: %4d%n",
                    area, total, correctas, prec, pts));
        }

        sb.append("\nInsignias actuales:\n");
        p.getInsignias().forEach((k, v) -> sb.append("  * ").append(k).append(": Nivel ").append(v).append("\n"));

        // Fortalezas y debilidades
        String mejorArea = null;
        String peorArea = null;
        double maxPrec = -1.0;
        double minPrec = 101.0;

        for (var entry : precisionPorArea.entrySet()) {
            double val = entry.getValue();
            if (val > maxPrec) { maxPrec = val; mejorArea = entry.getKey(); }
            if (val < minPrec) { minPrec = val; peorArea = entry.getKey(); }
        }

        sb.append("\nFortalezas y áreas a reforzar:\n");
        sb.append("  * Fortaleza principal: ").append(mejorArea).append(String.format(" (%.1f%%)%n", maxPrec));
        sb.append("  * Área de refuerzo:    ").append(peorArea).append(String.format(" (%.1f%%)%n", minPrec));

        List<String> errores = filtrados.stream()
                .map(RegistroActividad::getDetalleError)
                .filter(e -> !e.isBlank())
                .limit(5)
                .toList();
        if (!errores.isEmpty()) {
            sb.append("  * Errores recientes registrados:\n");
            errores.forEach(e -> sb.append("      - ").append(e).append("\n"));
        }
        return sb.toString();
    }

    // RF-6.2: Exploración de histórico -> crea archivo nuevo fechado por estudiante
    public Path exportarHistoricoFechado(PerfilEstudiante p, LocalDate desde, LocalDate hasta) throws IOException {
        Path carpeta = Paths.get("reportes_historicos");
        Files.createDirectories(carpeta);

        String fechaHoy = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String nombreLimpio = p.getNombre().replaceAll("[^a-zA-Z0-9_-]", "_");
        Path archivo = carpeta.resolve("historico_" + p.getId() + "_" + nombreLimpio + "_" + fechaHoy + ".txt");

        String contenido = generarReporteConsolidado(p, desde, hasta) +
                "\nDETALLE CRONOLÓGICO DE ACTIVIDADES:\n" +
                "------------------------------------------------------------\n";

        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write(contenido);
            for (RegistroActividad r : p.getHistorial()) {
                writer.write(String.format("[%s] %s (%s) -> %s | +%d pts | %.1fs%n",
                        r.getTimestamp(), r.getAsignatura(), r.getTipoEjercicio(),
                        r.isCorrecta() ? "OK" : "REVISAR", r.getPuntosObtenidos(), r.getTiempoSegundos()));
            }
        }
        return archivo;
    }
}
