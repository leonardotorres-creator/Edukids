package com.edukids.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class RegistroActividad {
    private final String asignatura; // "MATEMATICAS", "ESCRITURA", "HABITOS"
    private final String tipoEjercicio;
    private final boolean correcta;
    private final int puntosObtenidos;
    private final double tiempoSegundos;
    private final String detalleError;
    private final LocalDate fecha;
    private final LocalDateTime timestamp;

    public RegistroActividad(String asignatura, String tipoEjercicio, boolean correcta,
                             int puntosObtenidos, double tiempoSegundos, String detalleError) {
        this.asignatura = asignatura;
        this.tipoEjercicio = tipoEjercicio;
        this.correcta = correcta;
        this.puntosObtenidos = Math.max(0, puntosObtenidos);
        this.tiempoSegundos = Math.max(0.1, tiempoSegundos);
        this.detalleError = detalleError == null ? "" : detalleError;
        this.fecha = LocalDate.now();
        this.timestamp = LocalDateTime.now();
    }

    public String getAsignatura() { return asignatura; }
    public String getTipoEjercicio() { return tipoEjercicio; }
    public boolean isCorrecta() { return correcta; }
    public int getPuntosObtenidos() { return puntosObtenidos; }
    public double getTiempoSegundos() { return tiempoSegundos; }
    public String getDetalleError() { return detalleError; }
    public LocalDate getFecha() { return fecha; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
