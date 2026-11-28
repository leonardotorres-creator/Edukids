package com.edukids.ui;

import com.edukids.model.*;
import com.edukids.service.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

public class ConsolaApp {
    private final Scanner sc = new Scanner(System.in);
    private final PerfilService perfilService = new PerfilService();
    private final MatematicasService matService = new MatematicasService();
    private final EscrituraService escService = new EscrituraService();
    private final HabitosService habService = new HabitosService();
    private final GamificacionService gamService = new GamificacionService();
    private final ReporteService repService = new ReporteService();
    private final Random random = new Random();

    public void iniciar() {
        boolean ejecutando = true;
        while (ejecutando) {
            System.out.println("\n=== JUEGO EDUCATIVO INFANTIL (5 A 10 AÑOS) ===");
            System.out.println("1. Gestionar perfiles");
            System.out.println("2. Desafíos de matemáticas");
            System.out.println("3. Refuerzo de escritura y vocabulario");
            System.out.println("4. Trivias y rutinas de hábitos saludables");
            System.out.println("5. Ver insignias y cosméticos");
            System.out.println("6. Generar reporte y archivo histórico");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");

            String op = sc.nextLine().trim();
            switch (op) {
                case "1" -> menuPerfiles();
                case "2" -> jugarMatematicas();
                case "3" -> jugarEscritura();
                case "4" -> jugarHabitos();
                case "5" -> verGamificacion();
                case "6" -> generarReportes();
                case "0" -> ejecutando = false;
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    private PerfilEstudiante seleccionarEstudiante() {
        List<PerfilEstudiante> lista = perfilService.listarPerfiles();
        if (lista.isEmpty()) {
            System.out.println("Primero debes registrar un perfil en la opción 1.");
            return null;
        }
        for (PerfilEstudiante p : lista) {
            System.out.printf("  %s - %s (%d años, %s, Nivel %d, %d pts)%n",
                    p.getId(), p.getNombre(), p.getEdad(), p.getGradoEscolar(),
                    p.getNivelDificultad(), p.getPuntosTotales());
        }
        System.out.print("Ingresa el ID del estudiante: ");
        String id = sc.nextLine().trim();
        PerfilEstudiante p = perfilService.obtenerPerfil(id);
        if (p == null) System.out.println("ID no encontrado.");
        return p;
    }

    private void menuPerfiles() {
        System.out.println("\n--- Gestión de Perfiles ---");
        System.out.println("a) Registrar nuevo estudiante");
        System.out.println("b) Editar perfil");
        System.out.println("c) Calcular desempeño y nivel");
        System.out.print("Selecciona: ");
        String sub = sc.nextLine().trim().toLowerCase();

        if ("a".equals(sub)) {
            System.out.print("¿Registrar como anónimo? (s/n): ");
            boolean anon = sc.nextLine().trim().equalsIgnoreCase("s");
            String nombre = "";
            if (!anon) {
                System.out.print("Nombre del estudiante: ");
                nombre = sc.nextLine();
            }
            System.out.print("Edad (5 a 10): ");
            int edad = leerEntero();
            System.out.println(perfilService.registrarPerfil(nombre, anon, edad));
        } else if ("b".equals(sub)) {
            PerfilEstudiante p = seleccionarEstudiante();
            if (p == null) return;
            System.out.print("¿Modo anónimo? (s/n): ");
            boolean anon = sc.nextLine().trim().equalsIgnoreCase("s");
            String nombre = "";
            if (!anon) {
                System.out.print("Nuevo nombre: ");
                nombre = sc.nextLine();
            }
            System.out.print("Nueva edad: ");
            int edad = leerEntero();
            System.out.println(perfilService.editarPerfil(p.getId(), nombre, anon, edad));
        } else if ("c".equals(sub)) {
            PerfilEstudiante p = seleccionarEstudiante();
            if (p == null) return;
            System.out.println(perfilService.calcularYActualizarNivel(p));
        }
    }

    private void jugarMatematicas() {
        PerfilEstudiante p = seleccionarEstudiante();
        if (p == null) return;

        long inicio = System.nanoTime();
        var prob = matService.generarProblema(p);
        System.out.println("\n[Matemáticas - Nivel " + p.getNivelDificultad() + "] " + prob.enunciado());
        System.out.print("Tu respuesta: ");
        int resp = leerEntero();
        double seg = (System.nanoTime() - inicio) / 1_000_000_000.0;

        System.out.println(matService.evaluarRespuesta(p, prob, resp, seg));
        perfilService.calcularYActualizarNivel(p);
        mostrarNovedades(gamService.sincronizarRecompensas(p));
    }

    private void jugarEscritura() {
        PerfilEstudiante p = seleccionarEstudiante();
        if (p == null) return;

        System.out.println("\n1) Completar palabra y ortografía | 2) Vocabulario rápido");
        String tipo = sc.nextLine().trim();
        long inicio = System.nanoTime();

        if ("1".equals(tipo)) {
            var reto = BancoContenidos.RETOS_ESCRITURA.get(random.nextInt(BancoContenidos.RETOS_ESCRITURA.size()));
            System.out.println("Pista: " + reto.pista());
            System.out.print("Escribe la palabra completa: ");
            String palabra = sc.nextLine();
            double seg = (System.nanoTime() - inicio) / 1_000_000_000.0;
            System.out.println(escService.evaluarCompletarPalabra(p, reto, palabra, seg));
        } else {
            var reto = BancoContenidos.RETOS_VOCABULARIO.get(random.nextInt(BancoContenidos.RETOS_VOCABULARIO.size()));
            System.out.println("Oración: " + reto.oracion());
            for (int i = 0; i < reto.opciones().size(); i++) {
                System.out.println("  " + (i + 1) + ") " + reto.opciones().get(i));
            }
            System.out.print("Elige opción (1-" + reto.opciones().size() + "): ");
            int op = leerEntero() - 1;
            double seg = (System.nanoTime() - inicio) / 1_000_000_000.0;
            System.out.println(escService.evaluarVocabulario(p, reto, op, seg));
        }
        perfilService.calcularYActualizarNivel(p);
        mostrarNovedades(gamService.sincronizarRecompensas(p));
    }

    private void jugarHabitos() {
        PerfilEstudiante p = seleccionarEstudiante();
        if (p == null) return;

        System.out.println("\n1) Trivia de nutrición e higiene | 2) Check-list de rutinas diarias");
        String tipo = sc.nextLine().trim();

        if ("1".equals(tipo)) {
            long inicio = System.nanoTime();
            var trivia = BancoContenidos.TRIVIAS_HABITOS.get(random.nextInt(BancoContenidos.TRIVIAS_HABITOS.size()));
            System.out.println("[" + trivia.categoria() + "] " + trivia.pregunta());
            for (int i = 0; i < trivia.opciones().size(); i++) {
                System.out.println("  " + (i + 1) + ") " + trivia.opciones().get(i));
            }
            System.out.print("Elige opción: ");
            int op = leerEntero() - 1;
            double seg = (System.nanoTime() - inicio) / 1_000_000_000.0;
            System.out.println(habService.responderTrivia(p, trivia, op, seg));
        } else {
            List<Boolean> marcas = new ArrayList<>();
            System.out.println("Responde 's' (sí) o 'n' (no) para cada rutina:");
            for (String hab : BancoContenidos.RUTINAS_DIARIAS) {
                System.out.print("  - " + hab + " (s/n): ");
                marcas.add(sc.nextLine().trim().equalsIgnoreCase("s"));
            }
            System.out.println(habService.evaluarRutinasDiarias(p, marcas));
        }
        mostrarNovedades(gamService.sincronizarRecompensas(p));
    }

    private void verGamificacion() {
        PerfilEstudiante p = seleccionarEstudiante();
        if (p == null) return;

        mostrarNovedades(gamService.sincronizarRecompensas(p));
        System.out.println("\n--- Gamificación de " + p.getNombre() + " ---");
        System.out.println("Puntos: " + p.getPuntosTotales() + " | Racha máxima: " + p.getRachaMaxima());
        System.out.println("Cosmético aplicado: " + p.getCosmeticoAplicado());
        System.out.println("Cosméticos desbloqueados: " + p.getCosmeticosDesbloqueados());
        System.out.println("Insignias: " + p.getInsignias());
    }

    private void generarReportes() {
        PerfilEstudiante p = seleccionarEstudiante();
        if (p == null) return;

        LocalDate hoy = LocalDate.now();
        LocalDate desde = hoy.minusDays(30);
        System.out.println("\n" + repService.generarReporteConsolidado(p, desde, hoy));

        System.out.print("¿Exportar archivo histórico fechado en disco? (s/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("s")) {
            try {
                Path ruta = repService.exportarHistoricoFechado(p, desde, hoy);
                System.out.println("Archivo histórico creado en: " + ruta.toAbsolutePath());
            } catch (Exception e) {
                System.out.println("Error al exportar archivo: " + e.getMessage());
            }
        }
    }

    private void mostrarNovedades(List<String> novedades) {
        for (String n : novedades) {
            System.out.println("  ★ " + n);
        }
    }

    private int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Ingresa un número entero válido: ");
            }
        }
    }
}
