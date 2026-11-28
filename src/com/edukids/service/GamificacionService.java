package com.edukids.service;

import com.edukids.model.PerfilEstudiante;
import java.util.ArrayList;
import java.util.List;

public class GamificacionService {

    private record RecompensaNivel(int puntosRequeridos, String cosmetico) {}

    private static final List<RecompensaNivel> CATALOGO_COSMETICOS = List.of(
            new RecompensaNivel(60, "Gorra Pixel Dorada (Avatar)"),
            new RecompensaNivel(130, "Tema Espacial Nocturno (Interfaz)"),
            new RecompensaNivel(220, "Capa de Héroe del Saber (Avatar)"),
            new RecompensaNivel(320, "Marco Arcoíris Estelar (Interfaz)")
    );

    // RF-5.1 y RF-5.2: Registro de medallas/insignias y motor de conversión de puntos/niveles
    public List<String> sincronizarRecompensas(PerfilEstudiante p) {
        List<String> novedades = new ArrayList<>();

        long aciertosMat = p.getHistorial().stream()
                .filter(r -> "MATEMATICAS".equals(r.getAsignatura()) && r.isCorrecta()).count();
        long aciertosEsc = p.getHistorial().stream()
                .filter(r -> "ESCRITURA".equals(r.getAsignatura()) && r.isCorrecta()).count();

        int nivelMat = (int) (aciertosMat / 2);
        int nivelEsc = (int) (aciertosEsc / 2);

        if (nivelMat > p.getInsignias().getOrDefault("Insignia Matemáticas", 0)) {
            p.getInsignias().put("Insignia Matemáticas", nivelMat);
            novedades.add("Medalla desbloqueada: Insignia Matemáticas Nivel " + nivelMat);
        }
        if (nivelEsc > p.getInsignias().getOrDefault("Insignia Lectoescritura", 0)) {
            p.getInsignias().put("Insignia Lectoescritura", nivelEsc);
            novedades.add("Medalla desbloqueada: Insignia Lectoescritura Nivel " + nivelEsc);
        }
        if (p.getRachaMaxima() >= 3) {
            novedades.add("Logro de racha: ¡Racha máxima de " + p.getRachaMaxima() + " aciertos seguidos!");
        }

        for (RecompensaNivel item : CATALOGO_COSMETICOS) {
            if (p.getPuntosTotales() >= item.puntosRequeridos()
                    && !p.getCosmeticosDesbloqueados().contains(item.cosmetico())) {
                p.getCosmeticosDesbloqueados().add(item.cosmetico());
                p.setCosmeticoAplicado(item.cosmetico());
                novedades.add("Nuevo cosmético obtenido y aplicado: " + item.cosmetico());
            }
        }
        return novedades;
    }
}
