package edu.usbi.programa7;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RegresionTest {
    private final Regresion regresion = new Regresion();

    private Resultado calcularArchivo(String archivo) throws Exception {
        List<String> lineas = Files.readAllLines(Path.of(archivo));
        double[] x = new double[lineas.size()];
        double[] y = new double[lineas.size()];
        for (int i = 0; i < lineas.size(); i++) {
            String[] partes = lineas.get(i).split(",");
            x[i] = Double.parseDouble(partes[0]);
            y[i] = Double.parseDouble(partes[1]);
        }
        return regresion.calcular(x, y, 386);
    }

    @Test
    void verificaPruebaUnoDelPdf() throws Exception {
        Resultado resultado = calcularArchivo("datos/prueba1.csv");
        assertEquals(0.954496574, resultado.correlacion(), 1e-9);
        assertEquals(0.911063710, resultado.correlacionCuadrada(), 1e-9);
        assertEquals(1.77517e-5, resultado.areaColas(), 1e-10);
        assertEquals(-22.55253275, resultado.beta0(), 1e-8);
        assertEquals(1.727932426, resultado.beta1(), 1e-9);
        assertEquals(644.4293838, resultado.prediccion(), 1e-7);
        assertEquals(230.0017197, resultado.rango(), 1e-6);
        assertEquals(414.427664, resultado.limiteInferior(), 1e-6);
        assertEquals(874.4311035, resultado.limiteSuperior(), 1e-6);
    }

    @Test
    void verificaPruebaDosDelPdf() throws Exception {
        Resultado resultado = calcularArchivo("datos/prueba2.csv");
        assertEquals(0.933306898, resultado.correlacion(), 1e-9);
        assertEquals(0.871061766, resultado.correlacionCuadrada(), 1e-9);
        assertEquals(7.98203e-5, resultado.areaColas(), 1e-10);
        assertEquals(-4.038881575, resultado.beta0(), 1e-9);
        assertEquals(0.16812665, resultado.beta1(), 1e-9);
        assertEquals(60.85800528, resultado.prediccion(), 1e-8);
        assertEquals(27.55764748, resultado.rango(), 1e-6);
        assertEquals(33.3003578, resultado.limiteInferior(), 1e-6);
        assertEquals(88.41565276, resultado.limiteSuperior(), 1e-6);
    }

    @Test
    void calculaPendienteNegativaYRelacionPerfecta() {
        Resultado resultado = regresion.calcular(new double[]{1, 2, 3, 4}, new double[]{9, 7, 5, 3}, 5);
        assertEquals(-1, resultado.correlacion(), 1e-14);
        assertEquals(0, resultado.areaColas(), 1e-7);
        assertEquals(11, resultado.beta0(), 1e-12);
        assertEquals(-2, resultado.beta1(), 1e-12);
        assertEquals(1, resultado.prediccion(), 1e-12);
        assertEquals(0, resultado.rango(), 1e-12);
    }

    @Test
    void calculaRelacionNula() {
        Resultado resultado = regresion.calcular(new double[]{-1, 0, 1}, new double[]{1, -2, 1}, 0);
        assertEquals(0, resultado.correlacion(), 1e-12);
        assertEquals(1, resultado.areaColas(), 1e-10);
        assertEquals(0, resultado.beta1(), 1e-12);
        assertTrue(resultado.rango() > 0);
    }

    @Test
    void rechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(new double[]{1, 2}, new double[]{1, 2}, 3));
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(new double[]{1, 2, 3}, new double[]{1}, 3));
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(new double[]{1, 1, 1}, new double[]{1, 2, 3}, 3));
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(new double[]{1, 2, 3}, new double[]{2, 2, 2}, 3));
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(new double[]{1, 2, Double.NaN}, new double[]{1, 2, 3}, 3));
        assertThrows(IllegalArgumentException.class, () -> regresion.calcular(new double[]{1, 2, 3}, new double[]{1, 2, 3}, Double.POSITIVE_INFINITY));
    }

    @Test
    void verificaDistribucionTConUnGradoDeLibertad() {
        StudentT t = new StudentT();
        assertEquals(1, t.buscarX(0.25, 1), 1e-10);
        assertEquals(0.5, t.areaColas(1, 1), 1e-10);
        assertEquals(0, t.areaColas(Double.POSITIVE_INFINITY, 1));
    }

    @Test
    void ejecutaProgramaYVerificaArchivoYSuError(@TempDir Path directorio) throws Exception {
        Path archivo = directorio.resolve("datos.csv");
        Files.writeString(archivo, "1,9\n2,7\n3,5\n4,3\n");
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String clases = Path.of("target/classes").toAbsolutePath().toString();
        Process valido = new ProcessBuilder(java, "-cp", clases, App.class.getName(), archivo.toString(), "5")
                .directory(directorio.toFile()).redirectErrorStream(true).start();
        assertTrue(valido.waitFor(10, TimeUnit.SECONDS));
        assertEquals(0, valido.exitValue());
        String salida = Files.readString(directorio.resolve("output/output7.txt"));
        String consola = new String(valido.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(salida.contains("prediccion yk: 1.000000000"));
        assertTrue(consola.startsWith(salida));
        assertFalse(salida.matches("(?s).*[A-ZÀ-ÿ].*"));
        assertFalse(consola.matches("(?s).*[A-ZÀ-ÿ].*"));
        Files.writeString(archivo, "1,2\n3,invalido\n4,5\n");
        Process invalido = new ProcessBuilder(java, "-cp", clases, App.class.getName(), archivo.toString(), "5")
                .directory(directorio.toFile()).redirectErrorStream(true).start();
        assertTrue(invalido.waitFor(10, TimeUnit.SECONDS));
        assertNotEquals(0, invalido.exitValue());
        String error = new String(invalido.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(error.contains("linea 2"));
        assertFalse(error.matches("(?s).*[A-ZÀ-ÿ].*"));
    }
}
