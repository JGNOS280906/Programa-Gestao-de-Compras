package src.services;

import java.io.File;

public class CaminhoDados {
    public String obterPastaBase() {
        String home = System.getProperty("user.home");
        String caminhoDaPasta = home + File.separator + ".gestao-compras-recap" + File.separator;

        File diretorio = new File(caminhoDaPasta);
        if (!diretorio.exists()) {
            diretorio.mkdirs();
        }

        return caminhoDaPasta;
    }
}

