package changeenvironment.infrastructure.filesystem;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileManager {

    public static List<Path> listarEntradas(Path pasta, Predicate<Path> filtro) throws IOException {
        try (Stream<Path> entradas = Files.list(pasta)) {
            return entradas.filter(filtro).sorted().collect(Collectors.toList());
        }
    }

    public static int copiarArquivos(List<Path> arquivos, Path destino) throws IOException {
        if (!Files.isDirectory(destino)) {
            throw new IOException("A pasta de destino não está disponível: " + destino);
        }

        for (Path arquivo : arquivos) {
            Path alvo = destino.resolve(arquivo.getFileName());
            if (Files.isDirectory(alvo, LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("Já existe uma pasta com o mesmo nome no destino: " + alvo);
            }
        }

        int copiados = 0;
        for (Path arquivo : arquivos) {
            try {
                Path alvo = destino.resolve(arquivo.getFileName());
                Path temporario = Files.createTempFile(destino, ".config-", ".tmp");
                try {
                    Files.copy(arquivo, temporario, StandardCopyOption.REPLACE_EXISTING);
                    Files.move(temporario, alvo, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    try {
                        Files.deleteIfExists(temporario);
                    } catch (IOException falhaLimpeza) {
                        e.addSuppressed(falhaLimpeza);
                    }
                    throw e;
                }
                copiados++;
            } catch (IOException e) {
                throw new IOException("Falha ao copiar " + arquivo.getFileName()
                        + " após copiar " + copiados + " arquivo(s). " + e.getMessage(), e);
            }
        }
        return copiados;
    }

	
	public static String getLocalPath() {
		return System.getProperty("user.dir");
	}
	
	
    public static String getFirstLine(String fileName) throws IOException {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(fileName));
            String primeiraLinha = br.readLine();
            return primeiraLinha;
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
	
	
}
