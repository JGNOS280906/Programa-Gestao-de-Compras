package src.services;

import src.exceptions.PersistenciaException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

public class RepositorioDados {
    public void salvar(List<?> lista, String arquivo) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            oos.writeObject(lista);
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao gravar dados em " + arquivo, e);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> carregar(String arquivo, List<T> valorPadrao) {
        File f = new File(arquivo);
        if (!f.exists()) {
            return valorPadrao;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (List<T>) ois.readObject();
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao ler dados de " + arquivo, e);
        }
    }
}

