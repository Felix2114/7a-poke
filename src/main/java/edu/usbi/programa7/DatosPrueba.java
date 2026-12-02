package edu.usbi.programa7;

public record DatosPrueba(double[] x, double[] y, double estimacion) {
    public static DatosPrueba obtener(int numero) {
        double[] proxyPdf = {130, 650, 99, 150, 128, 302, 95, 945, 368, 961};
        double[] tamanoPdf = {186, 699, 132, 272, 291, 331, 199, 1890, 788, 1601};
        double[] horasPdf = {15.0, 69.9, 6.5, 22.4, 28.4, 65.9, 19.4, 198.7, 38.8, 138.2};
        double[] proxyInventado = {80, 120, 160, 200};
        double[] tamanoInventado = {95, 145, 175, 240};
        double[] horasInventadas = {8, 12.5, 14, 22};

        return switch (numero) {
            case 1 -> new DatosPrueba(proxyPdf, tamanoPdf, 386);
            case 2 -> new DatosPrueba(proxyPdf, horasPdf, 386);
            case 3 -> new DatosPrueba(proxyInventado, tamanoInventado, 180);
            case 4 -> new DatosPrueba(proxyInventado, horasInventadas, 180);
            default -> throw new IllegalArgumentException("selecciona una prueba del 1 al 4.");
        };
    }
}
