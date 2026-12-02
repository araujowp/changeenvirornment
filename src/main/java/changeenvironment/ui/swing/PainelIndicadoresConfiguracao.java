package changeenvironment.ui.swing;

import static changeenvironment.ui.swing.Home.AZUL;
import static changeenvironment.ui.swing.Home.BORDA;
import static changeenvironment.ui.swing.Home.FAIXA;
import static changeenvironment.ui.swing.Home.TEXTO;

import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;


import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

import changeenvironment.infrastructure.config.ReadConf;
import changeenvironment.model.TipoBancoDados;
import changeenvironment.service.ConfiguracaoCopiador;

final class PainelIndicadoresConfiguracao extends JPanel {

    private static final long serialVersionUID = 1L;
	private final ConfiguracaoCopiador configuracaoCopiador;
    private final JLabel labelBanco = Form.createLabelTitle("Banco de dados");
    private final JLabel labelBancoDesc = Form.createLabel("meu banco");

    private final JLabel labelCliente = Form.createLabelTitle("Cliente AV");
    private final JLabel labelClienteDesc = Form.createLabel("Descricao cliente");

    private final JLabel labelEnvironment = Form.createLabelTitle("Ambiente");
    private final JLabel labelEnvironmentDesc = Form.createLabel("Ambiente descrição");

    private final JLabel labelBancoVS = Form.createLabelTitle("Banco de dados VS");
    private final JLabel labelBancoVSDesc = Form.createLabel("Banco de dados VS");

    private SwingWorker<String[], Void> leituraConfiguracao;

    PainelIndicadoresConfiguracao(ConfiguracaoCopiador configuracaoCopiador) {
        super(new GridLayout(1, 4));
        this.configuracaoCopiador = configuracaoCopiador;
        setBackground(FAIXA);
        add(indicador(labelBanco, labelBancoDesc, false));
        add(indicador(labelCliente, labelClienteDesc, true));
        add(indicador(labelEnvironment, labelEnvironmentDesc, true));
        add(indicador(labelBancoVS, labelBancoVSDesc, true));
    }

    private JPanel indicador(JLabel rotulo, JLabel valor, boolean divisor) {
        JPanel painel = new JPanel(new GridLayout(2, 1, 0, 3));
        painel.setOpaque(false);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, divisor ? 1 : 0, 0, 0, BORDA),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        rotulo.setForeground(TEXTO);
        valor.setText("Carregando…");
        valor.setFont(valor.getFont().deriveFont(Font.BOLD, 18f));
        valor.setForeground(AZUL);
        painel.add(rotulo);
        painel.add(valor);
        return painel;
    }

    void atualizar() {
        if (leituraConfiguracao != null) {
            leituraConfiguracao.cancel(true);
        }
        leituraConfiguracao = new SwingWorker<String[], Void>() {
            @Override
            protected String[] doInBackground() throws IOException {
                Path config = configuracaoCopiador.caminhoDestino();
                ReadConf av = new ReadConf(config.resolve("vm_av_adm.conf").toString());
                ReadConf vs = new ReadConf(config.resolve("VM_VisualStore_Adm.conf").toString());
                return new String[] {
                        nomeBanco(av.getTag("DEFAULT.TIPOCONEXAO")),
                        av.getTag("CLIENTE"),
                        av.getTag("AMBIENTE"),
                        nomeBanco(vs.getTag("DEFAULT.TIPOCONEXAO"))
                };
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }
                try {
                    String[] valores = get();
                    exibirConfiguracao(valores[0], valores[1], valores[2], valores[3]);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    exibirConfiguracao(null, null, null, null);
                    System.err.println("Erro ao atualizar a configuração: " + e.getCause().getMessage());
                }
                revalidate();
                repaint();
            }
        };
        leituraConfiguracao.execute();
    }

    private String nomeBanco(String codigo) {
        try {
            TipoBancoDados banco = TipoBancoDados.getById(Byte.parseByte(codigo));
            return banco == null ? null : banco.name();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void exibirConfiguracao(String banco, String cliente, String ambiente, String bancoVs) {
        labelBancoDesc.setText(banco == null ? "Indisponível" : banco);
        labelClienteDesc.setText(cliente == null ? "Indisponível" : cliente);
        labelEnvironmentDesc.setText(ambiente == null ? "Indisponível" : ambiente);
        labelBancoVSDesc.setText(bancoVs == null ? "Indisponível" : bancoVs);
    }
}
