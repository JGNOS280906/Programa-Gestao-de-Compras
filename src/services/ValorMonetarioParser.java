package src.services;

import src.exceptions.ValorMonetarioException;

public class ValorMonetarioParser {
    public float converter(String texto) throws ValorMonetarioException {
        String valor = texto.trim()
                .replace("R$", "")
                .replace("r$", "")
                .replace("\u00A0", "")
                .replace(" ", "");

        if (valor.isEmpty()) {
            throw new ValorMonetarioException("Valor vazio");
        }

        int ultimaVirgula = valor.lastIndexOf(',');
        int ultimoPonto = valor.lastIndexOf('.');

        if (ultimaVirgula >= 0 && ultimoPonto >= 0) {
            if (ultimaVirgula > ultimoPonto) {
                valor = valor.replace(".", "").replace(",", ".");
            } else {
                valor = valor.replace(",", "");
            }
        } else if (ultimaVirgula >= 0) {
            valor = valor.replace(",", ".");
        } else if (ultimoPonto >= 0) {
            int primeiroPonto = valor.indexOf('.');
            int casasDepoisDoPonto = valor.length() - ultimoPonto - 1;
            if (primeiroPonto != ultimoPonto || casasDepoisDoPonto == 3) {
                valor = valor.replace(".", "");
            }
        }

        try {
            return Float.parseFloat(valor);
        } catch (NumberFormatException e) {
            throw new ValorMonetarioException("Valor monetário inválido: " + texto);
        }
    }
}

