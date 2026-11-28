package com.edukids.service;

import com.edukids.model.PerfilEstudiante;
import com.edukids.model.RegistroActividad;
import java.util.Random;

public class MatematicasService {
    private final Random random = new Random();

    public record ProblemaMatematico(String operacion, String enunciado,
                                     int respuestaCorrecta, String explicacion) {}

    // RF-2.1: Generador de operaciones aritméticas según nivel y edad
    public ProblemaMatematico generarProblema(PerfilEstudiante p) {
        int nivel = p.getNivelDificultad();
        String[] ops = (nivel <= 1)
                ? new String[]{"SUMA", "RESTA"}
                : new String[]{"SUMA", "RESTA", "MULTIPLICACION", "DIVISION"};
        String op = ops[random.nextInt(ops.length)];

        int maxNum = switch (nivel) {
            case 1 -> 10;
            case 2 -> 20;
            case 3 -> 50;
            case 4 -> 100;
            default -> 150;
        };

        return switch (op) {
            case "SUMA" -> {
                int a = random.nextInt(maxNum) + 1;
                int b = random.nextInt(maxNum) + 1;
                yield new ProblemaMatematico("SUMA", "¿Cuánto es " + a + " + " + b + "?",
                        a + b, "Sumamos " + a + " y " + b + " para obtener " + (a + b) + ".");
            }
            case "RESTA" -> {
                int a = random.nextInt(maxNum) + 2;
                int b = random.nextInt(a) + 1; // Evita resultados negativos
                yield new ProblemaMatematico("RESTA", "¿Cuánto es " + a + " - " + b + "?",
                        a - b, "A " + a + " le quitamos " + b + " y quedan " + (a - b) + ".");
            }
            case "MULTIPLICACION" -> {
                int a = random.nextInt(Math.min(10, nivel * 3 + 2)) + 2;
                int b = random.nextInt(Math.min(10, nivel * 2 + 3)) + 2;
                yield new ProblemaMatematico("MULTIPLICACION", "¿Cuánto es " + a + " × " + b + "?",
                        a * b, a + " grupos de " + b + " equivalen a " + (a * b) + ".");
            }
            default -> { // DIVISION exacta
                int divisor = random.nextInt(Math.min(9, nivel * 2 + 2)) + 2;
                int cociente = random.nextInt(Math.min(12, nivel * 3 + 2)) + 1;
                int dividendo = divisor * cociente;
                yield new ProblemaMatematico("DIVISION", "¿Cuánto es " + dividendo + " ÷ " + divisor + "?",
                        cociente, dividendo + " repartidos en " + divisor + " partes iguales dan " + cociente + ".");
            }
        };
    }

    // RF-2.2: Evaluación de respuestas y racha alcanzada
    public String evaluarRespuesta(PerfilEstudiante p, ProblemaMatematico problema,
                                   int respuestaUsuario, double tiempoSegundos) {
        boolean esCorrecta = (respuestaUsuario == problema.respuestaCorrecta());
        int puntos = 0;
        String detalleError = "";

        if (esCorrecta) {
            int basePuntos = 15 + (p.getNivelDificultad() * 5);
            int rachaFutura = p.getRachaActual() + 1;
            int bonoRacha = rachaFutura * 5;
            int bonoRapidez = tiempoSegundos <= 8.0 ? 10 : (tiempoSegundos <= 15.0 ? 5 : 0);
            puntos = basePuntos + bonoRacha + bonoRapidez;
        } else {
            detalleError = "Error en " + problema.operacion() + ": respondió " +
                    respuestaUsuario + " (esperado " + problema.respuestaCorrecta() + ")";
        }

        RegistroActividad reg = new RegistroActividad(
                "MATEMATICAS", problema.operacion(), esCorrecta, puntos, tiempoSegundos, detalleError);
        p.agregarActividad(reg);

        if (esCorrecta) {
            return String.format("¡Correcto! +%d pts (Racha actual: %d | Racha máx.: %d). Explicación: %s",
                    puntos, p.getRachaActual(), p.getRachaMaxima(), problema.explicacion());
        } else {
            return "Incorrecto. " + problema.explicacion();
        }
    }
}
