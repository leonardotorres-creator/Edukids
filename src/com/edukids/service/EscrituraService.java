package com.edukids.service;

import com.edukids.model.BancoContenidos;
import com.edukids.model.PerfilEstudiante;
import com.edukids.model.RegistroActividad;
import java.text.Normalizer;
import java.util.Locale;

public class EscrituraService {

    private String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinTildes.replaceAll("\\s+", " ");
    }

    // RF-3.1: Desafíos de completar palabras y ortografía
    public String evaluarCompletarPalabra(PerfilEstudiante p, BancoContenidos.RetoEscritura reto,
                                          String palabraIngresada, double tiempoSegundos) {
        String esperada = normalizar(reto.palabraObjetivo());
        String ingresada = normalizar(palabraIngresada);
        boolean correcta = esperada.equals(ingresada);
        int puntos = correcta ? 25 : 0;
        String error = correcta ? "" : "Ortografía/palabra incorrecta: '" + palabraIngresada +
                "' vs '" + reto.palabraObjetivo() + "'";

        p.agregarActividad(new RegistroActividad(
                "ESCRITURA", "COMPLETAR_ORTOGRAFIA", correcta, puntos, tiempoSegundos, error));

        if (correcta) {
            return "¡Excelente escritura! +" + puntos + " pts. Palabra verificada: [" +
                    reto.palabraObjetivo() + "] - " + reto.explicacion();
        }
        return "Revisa la ortografía. Tu intento: [" + palabraIngresada + "] -> Correcta: [" +
                reto.palabraObjetivo() + "]. " + reto.explicacion();
    }

    // RF-3.2: Vocabulario rápido (selección múltiple)
    public String evaluarVocabulario(PerfilEstudiante p, BancoContenidos.RetoVocabulario reto,
                                     int opcionElegida, double tiempoSegundos) {
        boolean correcta = (opcionElegida == reto.indiceCorrecto());
        int puntos = correcta ? 20 : 0;
        String error = correcta ? "" : "Vocabulario ('" + reto.palabraClave() + "'): eligió opción " + (opcionElegida + 1);

        p.agregarActividad(new RegistroActividad(
                "ESCRITURA", "VOCABULARIO_RAPIDO", correcta, puntos, tiempoSegundos, error));

        String opcionCorrectaTexto = reto.opciones().get(reto.indiceCorrecto());
        if (correcta) {
            return "¡Muy bien! +" + puntos + " pts. " + reto.explicacion();
        }
        return "Respuesta incorrecta. La opción correcta era (" + (reto.indiceCorrecto() + 1) +
                ") " + opcionCorrectaTexto + ". " + reto.explicacion();
    }
}
