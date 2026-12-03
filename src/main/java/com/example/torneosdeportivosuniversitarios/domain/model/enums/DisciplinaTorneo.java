package com.example.torneosdeportivosuniversitarios.domain.model.enums;

import java.util.Arrays;
import java.util.List;

public enum DisciplinaTorneo {
    FUTBOL("Fútbol"),
    VOLEIBOL("Voleibol"),
    BALONCESTO("Baloncesto"),
    FUTBOL_SALA("Fútbol Sala"),
    ATLETISMO("Atletismo"),
    AJEDREZ("Ajedrez"),
    TENIS_DE_MESA("Tenis de Mesa");

    private final String nombre;

    DisciplinaTorneo(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public static boolean esValida(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return false;
        }
        String normalizado = valor.trim().toUpperCase();
        for (DisciplinaTorneo d : values()) {
            if (d.name().equalsIgnoreCase(normalizado) || d.getNombre().equalsIgnoreCase(valor.trim())) {
                return true;
            }
        }
        return false;
    }

    public static List<String> getDisciplinasPermitidas() {
        return Arrays.stream(values()).map(DisciplinaTorneo::getNombre).toList();
    }
}
