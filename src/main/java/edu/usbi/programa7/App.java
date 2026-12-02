package edu.usbi.programa7;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.Locale;

public class App {
    public static void main(String[] args) {
        try {
            if (args.length > 1) {
                throw new IllegalArgumentException("indica solo el numero de prueba del 1 al 4.");
            }
            int primera = 1;
            int ultima = 4;
            if (args.length == 1) {
                try {
                    primera = Integer.parseInt(args[0]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("selecciona una prueba del 1 al 4.");
                }
                if (primera < 1 || primera > 4) {
                    throw new IllegalArgumentException("selecciona una prueba del 1 al 4.");
                }
                ultima = primera;
            }
            Path directorio = Path.of("output");
            Files.createDirectories(directorio);
            StringBuilder resultados = new StringBuilder();
            StringBuilder consola = new StringBuilder();
            for (int numero = primera; numero <= ultima; numero++) {
                DatosPrueba datos = DatosPrueba.obtener(numero);
                Resultado resultado = new Regresion().calcular(datos.x(), datos.y(), datos.estimacion());
                String cuerpo = String.format(Locale.US,
                        "cantidad de pares: %d%nestimacion xk: %.9f%ncorrelacion r: %.9f%n"
                        + "correlacion r2: %.9f%narea de las dos colas: %.9g%n"
                        + "beta 0: %.9f%nbeta 1: %.9f%nprediccion yk: %.9f%n"
                        + "desviacion residual: %.9f%nt critica (70%%): %.9f%nrango: %.9f%n"
                        + "limite inferior (70%%): %.9f%nlimite superior (70%%): %.9f%n",
                        resultado.cantidad(), datos.estimacion(), resultado.correlacion(), resultado.correlacionCuadrada(),
                        resultado.areaColas(), resultado.beta0(), resultado.beta1(), resultado.prediccion(),
                        resultado.desviacion(), resultado.tCritica(), resultado.rango(),
                        resultado.limiteInferior(), resultado.limiteSuperior());
                String texto = String.format(Locale.US, "prueba %d%s%n", numero,
                        numero >= 3 ? " (datos inventados)" : " (datos del pdf)") + cuerpo;
                Files.writeString(directorio.resolve("prueba" + numero + ".txt"), texto, StandardCharsets.UTF_8);
                if (resultados.length() > 0) {
                    resultados.append(System.lineSeparator());
                    consola.append(System.lineSeparator());
                }
                resultados.append(texto);
                consola.append(cuerpo);
            }
            Path salida = directorio.resolve("output7.txt");
            Files.writeString(salida, resultados, StandardCharsets.UTF_8);
            System.out.print(consola);
        } catch (IllegalArgumentException | ArithmeticException | IOException e) {
            String mensaje = Normalizer.normalize(String.valueOf(e.getMessage()), Normalizer.Form.NFD)
                    .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
            System.err.println("no se pudo realizar el calculo: " + mensaje);
            System.exit(1);
        }
    }
}
