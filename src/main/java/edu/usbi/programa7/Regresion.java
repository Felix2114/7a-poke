package edu.usbi.programa7;

public class Regresion {
    public Resultado calcular(double[] x, double[] y, double estimacion) {
        if (x == null || y == null || x.length != y.length || x.length < 3) {
            throw new IllegalArgumentException("Se necesitan al menos 3 pares de datos x,y.");
        }
        if (!Double.isFinite(estimacion)) {
            throw new IllegalArgumentException("La estimación debe ser un número finito.");
        }
        int n = x.length;
        double sumaX = 0;
        double sumaY = 0;
        for (int i = 0; i < n; i++) {
            if (!Double.isFinite(x[i]) || !Double.isFinite(y[i])) {
                throw new IllegalArgumentException("Los datos deben ser números finitos.");
            }
            sumaX += x[i];
            sumaY += y[i];
        }
        double promedioX = sumaX / n;
        double promedioY = sumaY / n;
        double sumaXX = 0;
        double sumaYY = 0;
        double sumaXY = 0;
        for (int i = 0; i < n; i++) {
            double diferenciaX = x[i] - promedioX;
            double diferenciaY = y[i] - promedioY;
            sumaXX += diferenciaX * diferenciaX;
            sumaYY += diferenciaY * diferenciaY;
            sumaXY += diferenciaX * diferenciaY;
        }
        if (!Double.isFinite(sumaXX) || !Double.isFinite(sumaYY) || !Double.isFinite(sumaXY)) {
            throw new IllegalArgumentException("Los valores son demasiado grandes para el cálculo.");
        }
        if (sumaXX == 0 || sumaYY == 0) {
            throw new IllegalArgumentException("Los valores de x y los de y deben variar.");
        }
        double beta1 = sumaXY / sumaXX;
        double beta0 = promedioY - beta1 * promedioX;
        double correlacion = sumaXY / Math.sqrt(sumaXX) / Math.sqrt(sumaYY);
        correlacion = Math.max(-1, Math.min(1, correlacion));
        double rCuadrada = correlacion * correlacion;
        double prediccion = beta0 + beta1 * estimacion;
        double sumaErrores = 0;
        for (int i = 0; i < n; i++) {
            double error = y[i] - (beta0 + beta1 * x[i]);
            sumaErrores += error * error;
        }
        double desviacion = Math.sqrt(sumaErrores / (n - 2));
        StudentT t = new StudentT();
        double estadistico = rCuadrada >= 1 ? Double.POSITIVE_INFINITY
                : Math.abs(correlacion) * Math.sqrt((n - 2) / (1 - rCuadrada));
        double areaColas = t.areaColas(estadistico, n - 2);
        double tCritica = t.buscarX(0.35, n - 2);
        double diferenciaEstimacion = estimacion - promedioX;
        double rango = tCritica * desviacion
                * Math.sqrt(1.0 + 1.0 / n + diferenciaEstimacion * diferenciaEstimacion / sumaXX);
        if (!Double.isFinite(prediccion) || !Double.isFinite(rango)) {
            throw new ArithmeticException("Los valores son demasiado grandes para calcular el resultado.");
        }
        return new Resultado(n, correlacion, rCuadrada, areaColas, beta0, beta1,
                prediccion, desviacion, tCritica, rango, prediccion - rango, prediccion + rango);
    }
}
