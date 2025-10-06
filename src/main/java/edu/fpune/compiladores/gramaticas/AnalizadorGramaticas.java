package edu.fpune.compiladores.gramaticas;

import java.util.ArrayList;
import java.util.List;

public class AnalizadorGramaticas {

    public String detectarTipo(String gramatica) {
        if (gramatica.contains("->") && gramatica.matches(".*[A-Z].*")) {
            return "Posible Gramática Libre de Contexto";
        }
        return "No clasificada";
    }

    public List<String> generarDerivaciones(String reglaInicial, String gramatica) {
        List<String> derivaciones = new ArrayList<>();

        // Dividir la gramática en reglas
        String[] reglas = gramatica.split("\\n");
        derivaciones.add(reglaInicial); // Paso inicial

        String actual = reglaInicial;

        // Hacer unas pocas derivaciones como ejemplo
        for (int paso = 0; paso < 3; paso++) {
            boolean reemplazoHecho = false;
            for (String regla : reglas) {
                String[] partes = regla.split("->");
                if (partes.length == 2) {
                    String noTerminal = partes[0].trim();
                    String producciones = partes[1].trim();

                    if (actual.contains(noTerminal)) {
                        String produccionElegida = producciones.split("\\|")[0].trim(); // Primera producción
                        actual = actual.replaceFirst(noTerminal, produccionElegida);
                        derivaciones.add(actual);
                        reemplazoHecho = true;
                        break;
                    }
                }
            }
            if (!reemplazoHecho) break; // No más reemplazos posibles
        }

        return derivaciones;
    }
}
