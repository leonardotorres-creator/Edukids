package com.edukids.model;

import java.util.*;

public class PerfilEstudiante {
    private final String id;
    private String nombre;
    private boolean anonimo;
    private int edad;
    private String gradoEscolar;
    private int nivelDificultad; // 1 a 5
    private int puntosTotales;
    private int rachaActual;
    private int rachaMaxima;
    private int totalEjercicios;
    private int totalAciertos;
    private double tiempoAcumuladoSegundos;
    private int bienestarHabitos; // 0 a 100

    // Insignias por área (RF-5.1)
    private final Map<String, Integer> insignias = new LinkedHashMap<>();
    // Cosméticos desbloqueados y aplicado (RF-5.2)
    private final List<String> cosmeticosDesbloqueados = new ArrayList<>();
    private String cosmeticoAplicado = "Avatar Explorador Básico";
    // Historial de actividades (RF-6.1 / RF-6.2)
    private final List<RegistroActividad> historial = new ArrayList<>();

    public PerfilEstudiante(String id, String nombre, boolean anonimo, int edad) {
        this.id = id;
        setNombre(nombre, anonimo);
        setEdad(edad);
        this.nivelDificultad = calcularNivelBasePorEdad(edad);
        insignias.put("Insignia Matemáticas", 0);
        insignias.put("Insignia Lectoescritura", 0);
        insignias.put("Insignia Hábitos Saludables", 0);
        cosmeticosDesbloqueados.add("Avatar Explorador Básico");
    }

    public static int calcularNivelBasePorEdad(int edad) {
        if (edad <= 6) return 1;
        if (edad == 7) return 2;
        if (edad == 8) return 3;
        if (edad == 9) return 4;
        return 5;
    }

    public static String asignarGradoPorEdad(int edad) {
        return switch (edad) {
            case 5 -> "Inicial 2 / Preparatoria";
            case 6 -> "1.º Educación Básica";
            case 7 -> "2.º Educación Básica";
            case 8 -> "3.º Educación Básica";
            case 9 -> "4.º Educación Básica";
            case 10 -> "5.º Educación Básica";
            default -> "Fuera del rango (5-10 años)";
        };
    }

    public void setNombre(String nombre, boolean anonimo) {
        this.anonimo = anonimo;
        if (anonimo || nombre == null || nombre.isBlank()) {
            this.nombre = "Estudiante Anónimo";
            this.anonimo = true;
        } else {
            this.nombre = nombre.trim();
        }
    }

    public void setEdad(int edad) {
        this.edad = edad;
        this.gradoEscolar = asignarGradoPorEdad(edad);
    }

    public void agregarActividad(RegistroActividad reg) {
        historial.add(reg);
        totalEjercicios++;
        tiempoAcumuladoSegundos += reg.getTiempoSegundos();
        if (reg.isCorrecta()) {
            totalAciertos++;
            rachaActual++;
            if (rachaActual > rachaMaxima) {
                rachaMaxima = rachaActual;
            }
        } else {
            rachaActual = 0;
        }
        puntosTotales += reg.getPuntosObtenidos();
    }

    public double getPrecisionPorcentaje() {
        if (totalEjercicios == 0) return 0.0;
        return (totalAciertos * 100.0) / totalEjercicios;
    }

    public double getTiempoPromedioSegundos() {
        if (totalEjercicios == 0) return 0.0;
        return tiempoAcumuladoSegundos / totalEjercicios;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public boolean isAnonimo() { return anonimo; }
    public int getEdad() { return edad; }
    public String getGradoEscolar() { return gradoEscolar; }
    public int getNivelDificultad() { return nivelDificultad; }
    public void setNivelDificultad(int nivelDificultad) {
        this.nivelDificultad = Math.max(1, Math.min(5, nivelDificultad));
    }
    public int getPuntosTotales() { return puntosTotales; }
    public int getRachaActual() { return rachaActual; }
    public int getRachaMaxima() { return rachaMaxima; }
    public int getTotalEjercicios() { return totalEjercicios; }
    public int getTotalAciertos() { return totalAciertos; }
    public double getTiempoAcumuladoSegundos() { return tiempoAcumuladoSegundos; }
    public int getBienestarHabitos() { return bienestarHabitos; }
    public void setBienestarHabitos(int bienestarHabitos) {
        this.bienestarHabitos = Math.max(0, Math.min(100, bienestarHabitos));
    }
    public Map<String, Integer> getInsignias() { return insignias; }
    public List<String> getCosmeticosDesbloqueados() { return cosmeticosDesbloqueados; }
    public String getCosmeticoAplicado() { return cosmeticoAplicado; }
    public void setCosmeticoAplicado(String cosmeticoAplicado) {
        this.cosmeticoAplicado = cosmeticoAplicado;
    }
    public List<RegistroActividad> getHistorial() { return historial; }
}
