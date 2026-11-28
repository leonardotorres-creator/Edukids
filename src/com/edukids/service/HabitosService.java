package com.edukids.service;

import com.edukids.model.BancoContenidos;
import com.edukids.model.PerfilEstudiante;
import com.edukids.model.RegistroActividad;
import java.util.List;

public class HabitosService {

    // RF-4.1: Banco interactivo de trivias de nutrición e higiene
    public String responderTrivia(PerfilEstudiante p, BancoContenidos.TriviaHabito trivia,
                                  int opcionElegida, double tiempoSegundos) {
        boolean correcta = (opcionElegida == trivia.indiceCorrecto());
        int puntos = correcta ? 20 : 5; // Pequeño incentivo de participación en trivia
        String error = correcta ? "" : "Trivia (" + trivia.categoria() + "): opción " + (opcionElegida + 1);

        p.agregarActividad(new RegistroActividad(
                "HABITOS", "TRIVIA_" + trivia.categoria().toUpperCase().replace(" ", "_"),
                correcta, puntos, tiempoSegundos, error));

        if (correcta) {
            int actual = p.getInsignias().getOrDefault("Insignia Hábitos Saludables", 0);
            p.getInsignias().put("Insignia Hábitos Saludables", actual + 1);
            return "¡Respuesta correcta! +" + puntos + " pts y +1 nivel en Insignia Hábitos Saludables. " +
                    trivia.explicacion();
        }
        return "No era esa opción. Respuesta correcta: " + trivia.opciones().get(trivia.indiceCorrecto()) +
                ". " + trivia.explicacion();
    }

    // RF-4.2: Registro y autoevaluación de rutinas (check-list)
    public String evaluarRutinasDiarias(PerfilEstudiante p, List<Boolean> completadas) {
        int total = BancoContenidos.RUTINAS_DIARIAS.size();
        int hechas = 0;
        for (Boolean b : completadas) {
            if (Boolean.TRUE.equals(b)) hechas++;
        }

        int bienestar = (int) Math.round((hechas * 100.0) / total);
        p.setBienestarHabitos(bienestar);

        int puntos = hechas * 10;
        boolean buenDia = hechas >= 4;
        if (buenDia) {
            int actual = p.getInsignias().getOrDefault("Insignia Hábitos Saludables", 0);
            p.getInsignias().put("Insignia Hábitos Saludables", actual + 1);
        }

        p.agregarActividad(new RegistroActividad(
                "HABITOS", "CHECKLIST_RUTINA", buenDia, puntos, 5.0,
                buenDia ? "" : "Completó solo " + hechas + "/" + total + " rutinas diarias"));

        String retroalimentacion = bienestar >= 80
                ? "¡Rutina ejemplar! Cuida tu cuerpo y mente cada día."
                : bienestar >= 50
                ? "¡Vas por buen camino! Mañana puedes completar una o dos rutinas más."
                : "Hoy faltaron varios hábitos por marcar. ¡Inténtalo paso a paso mañana!";

        return String.format("Bienestar diario: %d%% (%d/%d hábitos) | +%d pts | %s",
                bienestar, hechas, total, puntos, retroalimentacion);
    }
}