package changeenvironment.service;

import java.io.IOException;
import java.nio.file.Path;

import changeenvironment.infrastructure.config.ReadConf;
import changeenvironment.model.ConfiguracaoAmbiente;
import changeenvironment.model.TipoBancoDados;

public final class ConfiguracaoLeitor {

    private static final String CHAVE_TIPO_CONEXAO = "DEFAULT.TIPOCONEXAO";

    private final ConfiguracaoCopiador configuracaoCopiador;

    public ConfiguracaoLeitor(ConfiguracaoCopiador configuracaoCopiador) {
        this.configuracaoCopiador = configuracaoCopiador;
    }

    public ConfiguracaoAmbiente ler() throws IOException {
        Path config = configuracaoCopiador.caminhoDestino();
        ReadConf av = new ReadConf(config.resolve("vm_av_adm.conf").toString());
        ReadConf vs = new ReadConf(config.resolve("VM_VisualStore_Adm.conf").toString());
        return new ConfiguracaoAmbiente(
                nomeBanco(av.getTag(CHAVE_TIPO_CONEXAO)),
                av.getTag("CLIENTE"),
                av.getTag("AMBIENTE"),
                nomeBanco(vs.getTag(CHAVE_TIPO_CONEXAO)));
    }

    private String nomeBanco(String codigo) {
        try {
            return TipoBancoDados.getById(Byte.parseByte(codigo)).name();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
