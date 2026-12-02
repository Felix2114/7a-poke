package edu.usbi.programa7;

public class StudentT {
    private static final double ERROR = 1e-12;
    private static final int MAX_SEGMENTS = 1_310_720;

    public double buscarX(double p, int dof) {
        if (!Double.isFinite(p) || p < 0 || p >= 0.5 || dof <= 0) {
            throw new IllegalArgumentException("La probabilidad o los grados de libertad no son válidos.");
        }
        if (p == 0) {
            return 0;
        }
        double inferior = 0;
        double superior = 1;
        while (integrar(0, Math.atan(superior), dof) < p) {
            inferior = superior;
            superior *= 2;
            if (!Double.isFinite(superior)) {
                throw new ArithmeticException("No se pudo encontrar el límite de integración.");
            }
        }
        for (int i = 0; i < 200; i++) {
            double x = inferior + (superior - inferior) / 2;
            double valor = integrar(0, Math.atan(x), dof);
            if (Math.abs(valor - p) <= ERROR) {
                return x;
            }
            if (x == inferior || x == superior) {
                break;
            }
            if (valor < p) {
                inferior = x;
            } else {
                superior = x;
            }
        }
        throw new ArithmeticException("La búsqueda de t no convergió.");
    }

    public double areaColas(double x, int dof) {
        if (Double.isNaN(x) || x < 0 || dof <= 0) {
            throw new IllegalArgumentException("El valor de t o los grados de libertad no son válidos.");
        }
        if (Double.isInfinite(x)) {
            return 0;
        }
        return Math.min(1, Math.max(0, 2 * integrar(Math.atan(x), Math.PI / 2, dof)));
    }

    private double integrar(double inicio, double fin, int dof) {
        if (inicio == fin) {
            return 0;
        }
        double coeficiente = coeficiente(dof);
        int segmentos = 10;
        double anterior = simpson(inicio, fin, dof, coeficiente, segmentos);
        while (segmentos < MAX_SEGMENTS) {
            segmentos *= 2;
            double actual = simpson(inicio, fin, dof, coeficiente, segmentos);
            if (Math.abs(actual - anterior) / 15 <= ERROR) {
                return actual;
            }
            anterior = actual;
        }
        throw new ArithmeticException("La integración de Simpson no convergió.");
    }

    private double simpson(double inicio, double fin, int dof, double coeficiente, int segmentos) {
        double ancho = (fin - inicio) / segmentos;
        double suma = densidad(inicio, dof, coeficiente) + densidad(fin, dof, coeficiente);
        for (int i = 1; i < segmentos; i++) {
            suma += (i % 2 == 0 ? 2 : 4) * densidad(inicio + i * ancho, dof, coeficiente);
        }
        return suma * ancho / 3;
    }

    private double densidad(double angulo, int dof, double coeficiente) {
        double coseno = Math.cos(angulo);
        double tangente = Math.tan(angulo);
        return coeficiente * Math.exp(-((dof + 1.0) / 2) * Math.log1p(tangente * tangente / dof)
                - 2 * Math.log(coseno));
    }

    private double coeficiente(int dof) {
        if (dof >= 10_000) {
            double inverso = 1.0 / dof;
            return (1 - inverso / 4 + inverso * inverso / 32
                    + 5 * inverso * inverso * inverso / 128) / Math.sqrt(2 * Math.PI);
        }
        int v = dof % 2 == 0 ? 2 : 1;
        double resultado = v == 1 ? 1 / Math.PI : 1 / (2 * Math.sqrt(2));
        for (; v < dof; v += 2) {
            resultado *= (v + 1.0) / Math.sqrt((double) v * (v + 2.0));
        }
        return resultado;
    }
}
