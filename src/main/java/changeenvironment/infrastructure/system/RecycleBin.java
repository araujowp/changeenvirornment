package changeenvironment.infrastructure.system;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

public class RecycleBin {

    public static boolean clean() throws IOException, InterruptedException {
        String os = System.getProperty("os.name").toLowerCase();
        if (!os.contains("win")) {
            throw new UnsupportedOperationException("Suportado apenas no Windows.");
        }

        // Script PowerShell que chama diretamente a API nativa do Windows (shell32.dll)
        // Flags: 0x00000001 (NoConfirmation) | 0x00000002 (NoProgressUI) | 0x00000004 (NoSound) = 7
        String psScript =
                "$code = '[DllImport(\"shell32.dll\", CharSet = CharSet.Unicode)] " +
                "public static extern uint SHEmptyRecycleBin(IntPtr hwnd, string pszRootPath, uint dwFlags);'; " +
                "$type = Add-Type -MemberDefinition $code -Name 'Win32RecycleBin' -Namespace 'Win32' -PassThru; " +
                "$res = $type::SHEmptyRecycleBin([IntPtr]::Zero, $null, 7); " +
                "if ($res -ne 0 -and $res -ne 2147500037) { exit $res }";

        // Codifica em UTF-16LE Base64 para evitar qualquer problema de aspas ou acentuação no CMD/PowerShell
        String encodedCommand = Base64.getEncoder()
                .encodeToString(psScript.getBytes(StandardCharsets.UTF_16LE));

        ProcessBuilder processBuilder = new ProcessBuilder(
                "powershell.exe",
                "-NoProfile",
                "-NonInteractive",
                "-ExecutionPolicy", "Bypass",
                "-EncodedCommand", encodedCommand
        );

        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();

        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append(System.lineSeparator());
            }
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            System.err.println("Erro ao limpar lixeira. ExitCode: " + exitCode);
            System.err.println("Detalhes: " + output);
        }

        return exitCode == 0;
    }
}