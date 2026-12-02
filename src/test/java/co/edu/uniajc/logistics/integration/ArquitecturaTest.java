package co.edu.uniajc.logistics.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Guardas arquitectónicas sobre el código fuente: sin ciclos entre paquetes y sin
 * condicionales (if/else/switch) en los paquetes donde viven los patrones.
 */
class ArquitecturaTest {

    private static final Path RAIZ = Path.of("src/main/java/co/edu/uniajc/logistics");
    private static final Pattern IMPORT =
            Pattern.compile("^import\\s+co\\.edu\\.uniajc\\.logistics\\.([\\w.]+)\\.\\w+;", Pattern.MULTILINE);
    private static final Pattern CONDICIONAL = Pattern.compile("\\b(if|else|switch)\\b");

    private static List<Path> fuentes() throws IOException {
        try (Stream<Path> archivos = Files.walk(RAIZ)) {
            return archivos.filter(p -> p.toString().endsWith(".java")).toList();
        }
    }

    private static String paqueteDe(Path archivo) {
        Path carpeta = RAIZ.relativize(archivo).getParent();
        return carpeta == null ? "" : carpeta.toString().replace('/', '.').replace('\\', '.');
    }

    @Test
    void noHayDependenciasCircularesEntrePaquetes() throws IOException {
        Map<String, Set<String>> grafo = new HashMap<>();
        for (Path archivo : fuentes()) {
            String origen = paqueteDe(archivo);
            Matcher m = IMPORT.matcher(Files.readString(archivo));
            while (m.find()) {
                String destino = m.group(1);
                if (!destino.equals(origen) && !origen.isEmpty()) {
                    grafo.computeIfAbsent(origen, k -> new HashSet<>()).add(destino);
                }
            }
        }

        List<String> ciclo = buscarCiclo(grafo);

        assertTrue(ciclo.isEmpty(), "Dependencia circular entre paquetes: " + ciclo);
    }

    @Test
    void losPaquetesDeLosPatronesNoUsanIfElseNiSwitch() throws IOException {
        Set<String> paquetes = Set.of("state", "shipping", "events", "validation");
        List<String> infracciones = new ArrayList<>();
        for (Path archivo : fuentes()) {
            if (paquetes.contains(paqueteDe(archivo))) {
                for (String linea : Files.readAllLines(archivo)) {
                    String codigo = linea.strip();
                    boolean comentario = codigo.startsWith("//") || codigo.startsWith("*") || codigo.startsWith("/*");
                    if (!comentario && CONDICIONAL.matcher(codigo).find()) {
                        infracciones.add(archivo.getFileName() + ": " + codigo);
                    }
                }
            }
        }

        assertEquals(List.of(), infracciones);
    }

    private static List<String> buscarCiclo(Map<String, Set<String>> grafo) {
        Set<String> terminados = new HashSet<>();
        for (String nodo : grafo.keySet()) {
            List<String> ruta = new ArrayList<>();
            List<String> ciclo = visitar(nodo, grafo, ruta, terminados);
            if (!ciclo.isEmpty()) {
                return ciclo;
            }
        }
        return List.of();
    }

    private static List<String> visitar(String nodo, Map<String, Set<String>> grafo, List<String> ruta,
                                        Set<String> terminados) {
        if (ruta.contains(nodo)) {
            List<String> ciclo = new ArrayList<>(ruta.subList(ruta.indexOf(nodo), ruta.size()));
            ciclo.add(nodo);
            return ciclo;
        }
        if (terminados.contains(nodo)) {
            return List.of();
        }
        ruta.add(nodo);
        for (String vecino : grafo.getOrDefault(nodo, Set.of())) {
            List<String> ciclo = visitar(vecino, grafo, ruta, terminados);
            if (!ciclo.isEmpty()) {
                return ciclo;
            }
        }
        ruta.remove(ruta.size() - 1);
        terminados.add(nodo);
        return List.of();
    }
}
