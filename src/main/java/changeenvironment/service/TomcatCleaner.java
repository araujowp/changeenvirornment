package changeenvironment.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import changeenvironment.infrastructure.filesystem.FileManager;

public class TomcatCleaner {

    /**
     * Limpa os arquivos e pastas de deploy de uma aplicação no Tomcat
     * com base na variável de ambiente CATALINA_HOME.
     *
     * @param nomeWar Nome do arquivo WAR (sem a extensão .war)
     */
    public static void limparDeploy(String nomeWar) {
        if (nomeWar == null || nomeWar.isBlank()) {
            throw new IllegalArgumentException("O nome do WAR não pode ser nulo ou vazio.");
        }

        Path baseDir = caminhoBase();
        Path warFile = baseDir.resolve("webapps").resolve(nomeWar + ".war");
        try {
            apagarCaminho(warFile);
            limparPastasDeploy(baseDir, nomeWar);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void limparPastasDeploy(Path baseDir, String nomeWar) throws IOException {
        // 2. Apagar pasta <nome_war> de webapps
        Path webappsDir = baseDir.resolve("webapps").resolve(nomeWar);
        apagarCaminho(webappsDir);

        // 3. Apagar pasta <nome_war> de work\Catalina\localhost
        Path workDir = baseDir.resolve("work").resolve("Catalina").resolve("localhost").resolve(nomeWar);
        apagarCaminho(workDir);
    }

    /**
     * Equivalente ao "del" e "rmdir /s /q".
     * Apaga um arquivo ou um diretório inteiro recursivamente, sem lançar erro se não existir.
     */
    private static void apagarCaminho(Path alvo) throws IOException {
        if (Files.notExists(alvo)) {
            return;
        }

        try (Stream<Path> walk = Files.walk(alvo)) {
            for (Path caminho : walk.sorted(Comparator.reverseOrder()).toArray(Path[]::new)) {
                Files.deleteIfExists(caminho);
            }
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }


    public static List<Path> listarArquivosDeploy() throws IOException {
        return FileManager.listarEntradas(caminhoBase().resolve("webapps"),
                arquivo -> Files.isRegularFile(arquivo, LinkOption.NOFOLLOW_LINKS)
                        && extensaoDeploy(arquivo));
    }

    public static void ativarArquivosDeploy(List<Path> arquivos) throws IOException {
        Path webapps = caminhoBase().resolve("webapps");
        Map<Path, Path> destinosPorArquivo = new LinkedHashMap<>();
        Set<String> nomesDestino = new HashSet<>();
        for (Path arquivo : arquivos) {
            String nome = arquivo.getFileName().toString();
            if (!webapps.equals(arquivo.getParent()) || !nome.toLowerCase(Locale.ROOT).endsWith(".war_x")
                    || !Files.isRegularFile(arquivo, LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("Arquivo inválido para ativação: " + nome);
            }
            String nomeBase = nome.substring(0, nome.length() - ".war_x".length());
            int separador = nomeBase.indexOf("__");
            if (separador >= 0) {
                nomeBase = nomeBase.substring(0, separador);
            }
            if (nomeBase.isBlank()) {
                throw new IOException("Nome de destino vazio para: " + nome);
            }
            String nomeDestino = nomeBase + ".war";
            Path destino = webapps.resolve(nomeDestino);
            if (!nomesDestino.add(nomeDestino.toLowerCase(Locale.ROOT))
                    || Files.exists(destino, LinkOption.NOFOLLOW_LINKS)) {
                throw new FileAlreadyExistsException(nomeDestino);
            }
            destinosPorArquivo.put(arquivo, destino);
        }

        List<Path> publicados = new ArrayList<>();
        try {
            for (Map.Entry<Path, Path> entrada : destinosPorArquivo.entrySet()) {
                Path temporario = Files.createTempFile(webapps, ".ativar-", ".tmp");
                try {
                    Files.copy(entrada.getKey(), temporario, StandardCopyOption.REPLACE_EXISTING);
                    Files.move(temporario, entrada.getValue());
                    publicados.add(entrada.getValue());
                } catch (IOException e) {
                    removerCopia(temporario, e);
                    throw e;
                }
            }
        } catch (IOException e) {
            for (Path publicado : publicados) {
                removerCopia(publicado, e);
            }
            throw e;
        }
    }

    private static void removerCopia(Path arquivo, IOException falha) {
        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException e) {
            falha.addSuppressed(e);
        }
    }

    public static void limparArquivoDeploy(Path arquivo) throws IOException {
        Path baseDir = caminhoBase();
        if (!baseDir.resolve("webapps").equals(arquivo.getParent()) || !extensaoDeploy(arquivo)) {
            throw new IllegalArgumentException("Arquivo de deploy inválido: " + arquivo);
        }
        if (!Files.isRegularFile(arquivo, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }

        Files.deleteIfExists(arquivo);
        String nome = arquivo.getFileName().toString();
        if (nome.toLowerCase(Locale.ROOT).endsWith(".war")) {
            limparPastasDeploy(baseDir, nome.substring(0, nome.length() - 4));
        }
    }

    private static boolean extensaoDeploy(Path arquivo) {
        String nome = arquivo.getFileName().toString().toLowerCase(Locale.ROOT);
        return nome.endsWith(".jar") || nome.endsWith(".war") || nome.endsWith(".war_x");
    }

    private static Path caminhoBase() {
        String catalinaHome = System.getenv("CATALINA_HOME");
        if (catalinaHome == null || catalinaHome.isBlank()) {
            throw new IllegalStateException("A variável de ambiente CATALINA_HOME não está definida.");
        }
        return Path.of(catalinaHome).toAbsolutePath().normalize();
    }

    // Exemplo de uso
    public static void main(String[] args) {
        limparDeploy("vm_av_adm");
    }
}
