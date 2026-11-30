package changeenvironment.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import changeenvironment.infrastructure.filesystem.FileManager;
import changeenvironment.infrastructure.system.EnvironmentVariables;

public class ConfiguracaoCopiador {

    public List<Path> listarPastas() throws IOException {
        return listarSubpastas(pastaConfig());
    }

    public Path caminhoDestino() throws IOException {
        String vmixHome = EnvironmentVariables.getValue("VMIX_HOME");
        if (vmixHome == null || vmixHome.isBlank()) {
            throw new IOException("A variável de ambiente VMIX_HOME não está definida.");
        }

        try {
            return Path.of(vmixHome).resolve("config").toAbsolutePath().normalize();
        } catch (InvalidPathException e) {
            throw new IOException("VMIX_HOME contém um caminho inválido.", e);
        }
    }

    private Path pastaConfig() throws IOException {
        Path config = caminhoDestino();
        if (!Files.isDirectory(config)) {
            throw new IOException("A pasta de configurações não está disponível: " + config);
        }
        return config;
    }

    public List<Path> listarSubpastas(Path pasta) throws IOException {
        return FileManager.listarEntradas(pasta, Files::isDirectory);
    }

    public int copiar(Path origem) throws IOException {
        Path destino = pastaConfig();
        List<Path> arquivos = FileManager.listarEntradas(origem, arquivo ->
                Files.isRegularFile(arquivo) && arquivo.getFileName().toString()
                        .toLowerCase(Locale.ROOT).endsWith(".conf"));
        return FileManager.copiarArquivos(arquivos, destino);
    }
}
