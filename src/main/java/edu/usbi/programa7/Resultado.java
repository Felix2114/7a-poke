package edu.usbi.programa7;

public record Resultado(int cantidad, double correlacion, double correlacionCuadrada,
        double areaColas, double beta0, double beta1, double prediccion,
        double desviacion, double tCritica, double rango, double limiteInferior,
        double limiteSuperior) {
}
