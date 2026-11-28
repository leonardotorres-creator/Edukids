package com.edukids.service;

import com.edukids.model.PerfilEstudiante;
import java.util.*;

public class PerfilService {
    private final Map<String, PerfilEstudiante> perfiles = new LinkedHashMap<>();
    private int contadorId = 1;

    public String registrarPerfil(String nombre, boolean anonimo, int edad) {
        if (edad > 10) {
            return "El usuario supera los 10 años (edad ingresada: " + edad +
                    "). Este programa está enfocado en niños de 5 a 10 años.";
        }
        if (edad < 5) {
            return "La edad mínima recomendada para este nivel es 5 años.";
        }
        String id = "EST-" + String.format("%03d", contadorId++);
        PerfilEstudiante perfil = new PerfilEstudiante(id, nombre, anonimo, edad);
        perfiles.put(id, perfil);
        return "Perfil registrado con éxito. ID: " + id +
                " | Nombre: " + perfil.getNombre() +
                " | Grado: " + perfil.getGradoEscolar() +
                " | Nivel inicial: " + perfil.getNivelDificultad();
    }

    public String editarPerfil(String id, String nuevoNombre, boolean anonimo, int nuevaEdad) {
        PerfilEstudiante p = perfiles.get(id);
        if (p == null) {
            return "No se encontró el perfil con ID: " + id;
        }
        if (nuevaEdad > 10) {
            perfiles.remove(id);
            return "El estudiante superó los 10 años (" + nuevaEdad +
                    "). Por regla del sistema (RF-1.1), el perfil " + id + " fue eliminado.";
        }
        if (nuevaEdad < 5) {
            return "Edad inválida (" + nuevaEdad + "). Debe estar entre 5 y 10 años.";
        }
        p.setNombre(nuevoNombre, anonimo);
        p.setEdad(nuevaEdad);
        calcularYActualizarNivel(p);
        return "Perfil actualizado correctamente para " + id + " (" + p.getNombre() + ").";
    }

    public String verificarYEliminarSiSuperaEdad(String id) {
        PerfilEstudiante p = perfiles.get(id);
        if (p == null) return "Perfil no encontrado.";
        if (p.getEdad() > 10) {
            perfiles.remove(id);
            return "Perfil " + id + " eliminado por superar los 10 años.";
        }
        return "El estudiante tiene " + p.getEdad() + " años y permanece activo.";
    }

    // RF-1.2: Cálculo de nivel y estadísticas de desempeño
    public String calcularYActualizarNivel(PerfilEstudiante p) {
        double precision = p.getPrecisionPorcentaje();
        double tiempoProm = p.getTiempoPromedioSegundos();

        // Indicador de desempeño (0 a 100): 75% precisión + 25% rapidez relativa
        double factorRapidez = Math.max(0.0, Math.min(1.0, (20.0 - tiempoProm) / 15.0));
        double indiceDesempeno = (precision * 0.75) + (factorRapidez * 25.0);

        int nivelBase = PerfilEstudiante.calcularNivelBasePorEdad(p.getEdad());
        int ajusteNivel = 0;
        if (p.getTotalEjercicios() >= 3) {
            if (indiceDesempeno >= 80.0) ajusteNivel = 1;
            else if (indiceDesempeno < 45.0) ajusteNivel = -1;
        }
        p.setNivelDificultad(nivelBase + ajusteNivel);

        String categoria = indiceDesempeno >= 80 ? "Excelente"
                : indiceDesempeno >= 60 ? "Bueno"
                : "En desarrollo";

        return String.format("Indicador de desempeño: %.1f/100 (%s) | Precisión: %.1f%% | Tiempo prom.: %.1fs | Nivel calibrado: %d",
                indiceDesempeno, categoria, precision, tiempoProm, p.getNivelDificultad());
    }

    public PerfilEstudiante obtenerPerfil(String id) {
        return perfiles.get(id);
    }

    public List<PerfilEstudiante> listarPerfiles() {
        return new ArrayList<>(perfiles.values());
    }
}
