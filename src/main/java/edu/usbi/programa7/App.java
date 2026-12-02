package edu.usbi.programa7;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        try {
            String archivo;
            String valor;
            if (args.length == 0) {
                Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.print("archivo de datos x,y: ");
                if (!scanner.hasNextLine()) throw new IllegalArgumentException("Falta el archivo de datos.");
                archivo = scanner.nextLine().trim();
                System.out.print("estimacion xk: ");
                if (!scanner.hasNextLine()) throw new IllegalArgumentException("Falta la estimación xk.");
                valor = scanner.nextLine().trim();
            } else if (args.length == 2) {
                archivo = args[0];
                valor = args[1];
            } else {
                throw new IllegalArgumentException("Uso: java -jar programa-7a-1.0-SNAPSHOT.jar [archivo.csv xk]");
            }
            double estimacion = Double.parseDouble(valor.replace(',', '.'));
            List<String> lineas = Files.readAllLines(Path.of(archivo), StandardCharsets.UTF_8);
            List<Double> valoresX = new ArrayList<>();
            List<Double> valoresY = new ArrayList<>();
            for (int i = 0; i < lineas.size(); i++) {
                String linea = lineas.get(i).trim();
                if (linea.isEmpty()) continue;
                String[] datos = linea.split(",", -1);
                if (datos.length != 2) {
                    throw new IllegalArgumentException("La línea " + (i + 1) + " debe contener dos números separados por coma.");
                }
                try {
                    valoresX.add(Double.parseDouble(datos[0].trim()));
                    valoresY.add(Double.parseDouble(datos[1].trim()));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Número inválido en la línea " + (i + 1) + ".");
                }
            }
            double[] x = valoresX.stream().mapToDouble(Double::doubleValue).toArray();
            double[] y = valoresY.stream().mapToDouble(Double::doubleValue).toArray();
            Resultado resultado = new Regresion().calcular(x, y, estimacion);
            String texto = String.format(Locale.US,
                    "cantidad de pares: %d%nestimacion xk: %.9f%ncorrelacion r: %.9f%n"
                    + "correlacion r2: %.9f%narea de las dos colas: %.9g%n"
                    + "beta 0: %.9f%nbeta 1: %.9f%nprediccion yk: %.9f%n"
                    + "desviacion residual: %.9f%nt critica (70%%): %.9f%nrango: %.9f%n"
                    + "limite inferior (70%%): %.9f%nlimite superior (70%%): %.9f%n",
                    resultado.cantidad(), estimacion, resultado.correlacion(), resultado.correlacionCuadrada(),
                    resultado.areaColas(), resultado.beta0(), resultado.beta1(), resultado.prediccion(),
                    resultado.desviacion(), resultado.tCritica(), resultado.rango(),
                    resultado.limiteInferior(), resultado.limiteSuperior());
            Path salida = Path.of("output", "output7.txt");
            Files.createDirectories(salida.getParent());
            Files.writeString(salida, texto, StandardCharsets.UTF_8);
            System.out.print(texto);
            System.out.println("resultado guardado en " + salida);
        } catch (IllegalArgumentException | ArithmeticException | IOException e) {
            String mensaje = Normalizer.normalize(String.valueOf(e.getMessage()), Normalizer.Form.NFD)
                    .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
            System.err.println("no se pudo realizar el calculo: " + mensaje);
            System.exit(1);
        }
    }
}
