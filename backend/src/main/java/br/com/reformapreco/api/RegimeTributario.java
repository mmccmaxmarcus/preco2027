package br.com.reformapreco.api;

public enum RegimeTributario {
    SIMPLES,
    SIMPLES_HIBRIDO,
    LUCRO_PRESUMIDO,
    LUCRO_REAL;

    public static RegimeTributario from(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Informe o regime tributario.");
        }
        try {
            return RegimeTributario.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Regime tributario invalido: " + valor
                            + ". Use SIMPLES, SIMPLES_HIBRIDO, LUCRO_PRESUMIDO ou LUCRO_REAL.");
        }
    }
}
