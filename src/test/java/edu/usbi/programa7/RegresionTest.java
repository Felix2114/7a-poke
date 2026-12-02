package edu.usbi.programa7;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RegresionTest {
    private final Regresion regresion = new Regresion();

    private Resultado calcularPrueba(int numero) {
        DatosPrueba datos = DatosPrueba.obtener(numero);
        return regresion.calcular(datos.x(), datos.y(), datos.estimacion());
    }

    @Test
    void verificaPruebaUnoDelPdf() throws Exception {
        Resultado resultado = calcularPrueba(1);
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
        Resultado resultado = calcularPrueba(2);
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
    void verificaPruebasConDatosInventados() {
        Resultado prueba3 = calcularPrueba(3);
        assertEquals(0.990539480711, prueba3.correlacion(), 1e-9);
        assertEquals(0.009460519289, prueba3.areaColas(), 1e-9);
        assertEquals(1.0, prueba3.beta0(), 1e-9);
        assertEquals(1.1625, prueba3.beta1(), 1e-9);
        assertEquals(210.25, prueba3.prediccion(), 1e-9);
        assertEquals(17.002234570554, prueba3.rango(), 1e-7);
        assertEquals(193.247765429445, prueba3.limiteInferior(), 1e-7);
        assertEquals(227.252234570554, prueba3.limiteSuperior(), 1e-7);

        Resultado prueba4 = calcularPrueba(4);
        assertEquals(0.962222198680, prueba4.correlacion(), 1e-9);
        assertEquals(0.037777801320, prueba4.areaColas(), 1e-9);
        assertEquals(-1.1, prueba4.beta0(), 1e-9);
        assertEquals(0.10875, prueba4.beta1(), 1e-9);
        assertEquals(18.475, prueba4.prediccion(), 1e-9);
        assertEquals(3.248540396221, prueba4.rango(), 1e-7);
        assertEquals(15.226459603778, prueba4.limiteInferior(), 1e-7);
        assertEquals(21.723540396221, prueba4.limiteSuperior(), 1e-7);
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
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String clases = Path.of("target/classes").toAbsolutePath().toString();
        Process valido = new ProcessBuilder(java, "-cp", clases, App.class.getName())
                .directory(directorio.toFile()).redirectErrorStream(true).start();
        assertTrue(valido.waitFor(10, TimeUnit.SECONDS));
        assertEquals(0, valido.exitValue());
        String salida = Files.readString(directorio.resolve("output/output7.txt"));
        String consola = new String(valido.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(salida.contains("prueba 1 (datos del pdf)"));
        assertTrue(salida.contains("prueba 3 (datos inventados)"));
        assertTrue(salida.contains("prueba 4 (datos inventados)"));
        for (int i = 1; i <= 4; i++) {
            assertTrue(Files.readString(directorio.resolve("output/prueba" + i + ".txt"))
                    .startsWith("prueba " + i));
        }
        assertTrue(consola.contains("prediccion yk: 644.429383764"));
        assertTrue(consola.contains("prediccion yk: 18.475000000"));
        assertFalse(consola.contains("prueba "));
        assertFalse(consola.contains("datos inventados"));
        assertFalse(consola.contains("datos del pdf"));
        assertFalse(consola.contains("resultado guardado"));
        assertFalse(salida.matches("(?s).*[A-ZÀ-ÿ].*"));
        assertFalse(consola.matches("(?s).*[A-ZÀ-ÿ].*"));
        Process seleccion = new ProcessBuilder(java, "-cp", clases, App.class.getName(), "3")
                .directory(directorio.toFile()).redirectErrorStream(true).start();
        assertTrue(seleccion.waitFor(10, TimeUnit.SECONDS));
        assertEquals(0, seleccion.exitValue());
        String consolaSeleccion = new String(seleccion.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(consolaSeleccion.contains("prediccion yk: 210.250000000"));
        assertFalse(consolaSeleccion.contains("prueba "));
        assertFalse(consolaSeleccion.contains("resultado guardado"));
        assertTrue(Files.readString(directorio.resolve("output/output7.txt")).startsWith("prueba 3 (datos inventados)"));

        Process invalido = new ProcessBuilder(java, "-cp", clases, App.class.getName(), "5")
                .directory(directorio.toFile()).redirectErrorStream(true).start();
        assertTrue(invalido.waitFor(10, TimeUnit.SECONDS));
        assertNotEquals(0, invalido.exitValue());
        String error = new String(invalido.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(error.contains("selecciona una prueba del 1 al 4"));
        assertFalse(error.matches("(?s).*[A-ZÀ-ÿ].*"));
    }
}
