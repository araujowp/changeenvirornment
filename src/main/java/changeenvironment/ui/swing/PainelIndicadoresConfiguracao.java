package changeenvironment.ui.swing;

import static changeenvironment.ui.swing.Home.AZUL;
import static changeenvironment.ui.swing.Home.BORDA;
import static changeenvironment.ui.swing.Home.FAIXA;
import static changeenvironment.ui.swing.Home.TEXTO;

import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

import changeenvironment.model.ConfiguracaoAmbiente;
import changeenvironment.service.ConfiguracaoLeitor;

final class PainelIndicadoresConfiguracao extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final ConfiguracaoAmbiente CONFIGURACAO_INDISPONIVEL =
            new ConfiguracaoAmbiente(null, null, null, null);

    private final ConfiguracaoLeitor configuracaoLeitor;
    private final JLabel labelBanco = Form.createLabelTitle("Banco de dados");
    private final JLabel labelBancoDesc = Form.createLabel("meu banco");

    private final JLabel labelCliente = Form.createLabelTitle("Cliente AV");
    private final JLabel labelClienteDesc = Form.createLabel("Descricao cliente");

    private final JLabel labelEnvironment = Form.createLabelTitle("Ambiente");
    private final JLabel labelEnvironmentDesc = Form.createLabel("Ambiente descrição");

    private final JLabel labelBancoVS = Form.createLabelTitle("Banco de dados VS");
    private final JLabel labelBancoVSDesc = Form.createLabel("Banco de dados VS");

    private SwingWorker<ConfiguracaoAmbiente, Void> leituraConfiguracao;

    PainelIndicadoresConfiguracao(ConfiguracaoLeitor configuracaoLeitor) {
        super(new GridLayout(1, 4));
        this.configuracaoLeitor = configuracaoLeitor;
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
        leituraConfiguracao = new SwingWorker<ConfiguracaoAmbiente, Void>() {
            @Override
            protected ConfiguracaoAmbiente doInBackground() throws IOException {
                return configuracaoLeitor.ler();
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }
                try {
                    exibirConfiguracao(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    exibirConfiguracao(CONFIGURACAO_INDISPONIVEL);
                    System.err.println("Erro ao atualizar a configuração: " + e.getCause().getMessage());
                }
                revalidate();
                repaint();
            }
        };
        leituraConfiguracao.execute();
    }

    private void exibirConfiguracao(ConfiguracaoAmbiente configuracao) {
        labelBancoDesc.setText(textoIndicador(configuracao.getBancoAv()));
        labelClienteDesc.setText(textoIndicador(configuracao.getCliente()));
        labelEnvironmentDesc.setText(textoIndicador(configuracao.getAmbiente()));
        labelBancoVSDesc.setText(textoIndicador(configuracao.getBancoVs()));
    }

    private String textoIndicador(String valor) {
        return valor == null ? "Indisponível" : valor;
    }
}
