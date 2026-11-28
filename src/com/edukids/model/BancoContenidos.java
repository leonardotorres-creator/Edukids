package com.edukids.model;

import java.util.List;

public class BancoContenidos {

    public record RetoEscritura(String pista, String palabraObjetivo, String explicacion) {}

    public record RetoVocabulario(String oracion, String palabraClave,
                                  List<String> opciones, int indiceCorrecto, String explicacion) {}

    public record TriviaHabito(String categoria, String pregunta,
                               List<String> opciones, int indiceCorrecto, String explicacion) {}

    public static final List<RetoEscritura> RETOS_ESCRITURA = List.of(
            new RetoEscritura("Animal que dice 'miau' y trepa tejados: _ a t o", "gato",
                    "Se escribe con 'g' inicial y termina en 'o': gato."),
            new RetoEscritura("Fruta amarilla y alargada que comen los monos: b _ n _ n _", "banana",
                    "Todas sus vocales son 'a': b-a-n-a-n-a."),
            new RetoEscritura("Astro que nos da luz y calor de día: s _ l", "sol",
                    "Palabra corta de tres letras con la vocal 'o': sol."),
            new RetoEscritura("Hábito de limpiar los dientes después de comer: c _ p i l l a r", "cepillar",
                    "Se escribe con 'c' al inicio y doble 'l' (ll): cepillar."),
            new RetoEscritura("Lugar donde guardamos libros para leer: b i b l i _ t _ c a", "biblioteca",
                    "Lleva 'i', 'o' y 'e' en sus sílabas medias: biblioteca.")
    );

    public static final List<RetoVocabulario> RETOS_VOCABULARIO = List.of(
            new RetoVocabulario("El perro 'leal' esperó a su dueño en la puerta.", "leal",
                    List.of("Fiel y que no abandona", "Muy rápido al correr", "Que duerme todo el día"), 0,
                    "'Leal' significa fiel o constante en el afecto."),
            new RetoVocabulario("Tomar agua 'potable' cuida nuestra salud.", "potable",
                    List.of("Agua con sal de mar", "Agua segura y limpia para beber", "Agua congelada"), 1,
                    "El agua potable es apta para el consumo humano sin riesgos."),
            new RetoVocabulario("El árbol 'frondoso' daba mucha sombra en el patio.", "frondoso",
                    List.of("Seco y sin ramas", "Pequeño como una maceta", "Con muchas hojas y ramas"), 2,
                    "'Frondoso' describe a una planta con abundante follaje.")
    );

    public static final List<TriviaHabito> TRIVIAS_HABITOS = List.of(
            new TriviaHabito("Higiene personal",
                    "¿Durante cuántos segundos como mínimo se recomienda lavarse las manos con agua y jabón?",
                    List.of("5 segundos", "20 segundos", "2 segundos"), 1,
                    "Lavarse las manos al menos 20 segundos elimina mejor los gérmenes."),
            new TriviaHabito("Alimentación saludable",
                    "¿Qué opción forma parte de un refrigerio equilibrado diario?",
                    List.of("Fruta fresca y agua", "Gaseosa y caramelos en exceso", "Solo frituras saladas"), 0,
                    "Las frutas aportan vitaminas, fibra e hidratación natural."),
            new TriviaHabito("Descanso y sueño",
                    "¿Por qué es importante dormir bien en edad escolar (5 a 10 años)?",
                    List.of("Para no hacer tareas", "Para recuperar energía, crecer y concentrarse", "Para ver más televisión"), 1,
                    "El sueño reparador fortalece la memoria, el ánimo y el sistema inmune."),
            new TriviaHabito("Higiene bucal",
                    "¿Con qué frecuencia diaria se recomienda cepillarse los dientes?",
                    List.of("Una vez al mes", "Después de cada comida principal (unas 3 veces)", "Solo los fines de semana"), 1,
                    "Cepillarse después de comer previene caries y mantiene encías sanas.")
    );

    public static final List<String> RUTINAS_DIARIAS = List.of(
            "Lavé mis manos antes de comer y después de ir al baño",
            "Cepillé mis dientes al despertar y antes de dormir",
            "Comí frutas o verduras durante el día",
            "Tomé suficiente agua natural",
            "Realicé actividad física o juego activo",
            "Dormí a una hora adecuada para descansar bien"
    );
}
