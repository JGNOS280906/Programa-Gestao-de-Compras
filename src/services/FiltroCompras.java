package src.services;

import src.exceptions.DataInvalidaException;
import src.models.Compra;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FiltroCompras {
    public List<Compra> filtrarPorPeriodo(List<Compra> compras, String inicio, String fim) throws DataInvalidaException {
        if (inicio.trim().isEmpty() && fim.trim().isEmpty()) {
            return compras;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);

        Date dataInicio = null;
        Date dataFim = null;

        try {
            if (!inicio.trim().isEmpty()) dataInicio = sdf.parse(inicio);
            if (!fim.trim().isEmpty()) dataFim = sdf.parse(fim);
        } catch (ParseException e) {
            throw new DataInvalidaException("Erro de formatação na data! Use o calendário para garantir o padrão dd/MM/aaaa.", e);
        }

        List<Compra> filtradas = new ArrayList<>();
        for (Compra compra : compras) {
            try {
                Date dataCompra = sdf.parse(compra.getData());
                boolean passaInicio = dataInicio == null || !dataCompra.before(dataInicio);
                boolean passaFim = dataFim == null || !dataCompra.after(dataFim);

                if (passaInicio && passaFim) {
                    filtradas.add(compra);
                }
            } catch (ParseException ignored) {
            }
        }

        return filtradas;
    }
}

