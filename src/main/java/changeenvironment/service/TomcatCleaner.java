package changeenvironment.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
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

        System.out.println("Nome do war: " + nomeWar);

        Path baseDir = caminhoBase();

        // 1. Apagar <nome_war>.war de webapps
        Path warFile = baseDir.resolve("webapps").resolve(nomeWar + ".war");
        System.out.println("Apagando " + nomeWar + ".war de webapps...");
        apagarCaminho(warFile);

        limparPastasDeploy(baseDir, nomeWar);
    }

    private static void limparPastasDeploy(Path baseDir, String nomeWar) {
        // 2. Apagar pasta <nome_war> de webapps
        Path webappsDir = baseDir.resolve("webapps").resolve(nomeWar);
        System.out.println("Apagando pasta " + nomeWar + " de webapps...");
        apagarCaminho(webappsDir);

        // 3. Apagar pasta <nome_war> de work\Catalina\localhost
        Path workDir = baseDir.resolve("work").resolve("Catalina").resolve("localhost").resolve(nomeWar);
        System.out.println("Apagando pasta " + nomeWar + " de work\\Catalina\\localhost...");
        apagarCaminho(workDir);
    }

    /**
     * Equivalente ao "del" e "rmdir /s /q".
     * Apaga um arquivo ou um diretório inteiro recursivamente, sem lançar erro se não existir.
     */
    private static void apagarCaminho(Path alvo) {
        if (!Files.exists(alvo)) {
            System.out.println(" -> Não encontrado (ignorado): " + alvo);
            return;
        }

        try (Stream<Path> walk = Files.walk(alvo)) {
            walk.sorted(Comparator.reverseOrder()) // Ordena de trás para frente para apagar arquivos antes das pastas
                .forEach(caminho -> {
                    try {
                        Files.delete(caminho);
                    } catch (IOException e) {
                        System.err.println(" -> Falha ao apagar: " + caminho + " (" + e.getMessage() + ")");
                    }
                });
            System.out.println(" -> Removido com sucesso: " + alvo);
        } catch (IOException e) {
            System.err.println(" -> Erro ao percorrer o diretório: " + alvo + " (" + e.getMessage() + ")");
        }
    }


    public static List<Path> listarArquivosDeploy() throws IOException {
        return FileManager.listarEntradas(caminhoBase().resolve("webapps"),
                arquivo -> Files.isRegularFile(arquivo, LinkOption.NOFOLLOW_LINKS)
                        && extensaoDeploy(arquivo));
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
