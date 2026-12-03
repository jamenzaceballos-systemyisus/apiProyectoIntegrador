package com.example.torneosdeportivosuniversitarios.application.port.out;

import java.util.List;

public interface CacheManagementPort {
    void limpiarCaches(List<String> nombresCache);
    List<String> obtenerNombresCache();
}
