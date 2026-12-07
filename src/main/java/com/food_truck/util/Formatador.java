package com.food_truck.util;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatação e comparação de textos usadas pelas telas. */
public final class Formatador {

    private static final Locale BRASIL = Locale.of("pt", "BR");

    private static final DateTimeFormatter DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formatador() {
    }

    public static String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(BRASIL).format(valor);
    }

    public static String dataHora(LocalDateTime data) {
        return data.format(DATA_HORA);
    }

    /** Pesquisa sem diferenciar maiúsculas nem acentos: "agua" encontra "Água". */
    public static boolean contem(String texto, String busca) {
        return normalizar(texto).contains(normalizar(busca));
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
