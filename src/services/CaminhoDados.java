package src.services;

import java.io.File;

public class CaminhoDados {
    public String obterPastaBase() {
        String home = System.getProperty("user.home");
        String os = System.getProperty("os.name").toLowerCase();
        String caminhoDaPasta;

        if (os.contains("win")) {
            caminhoDaPasta = home + "\\OneDrive\\App Gestao De Compras Recap\\";
        } else if (os.contains("mac")) {
            caminhoDaPasta = home + "/OneDrive/App Gestao De Compras Recap/";
        } else {
            caminhoDaPasta = home + "/App Gestao De Compras Recap/";
        }

        File diretorio = new File(caminhoDaPasta);
        if (!diretorio.exists()) {
            diretorio.mkdirs();
        }

        return caminhoDaPasta;
    }
}

