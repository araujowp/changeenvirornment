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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

import changeenvironment.model.ConfiguracaoAmbiente;
import changeenvironment.service.ConfiguracaoLeitor;

final class PainelIndicadoresConfiguracao extends JPanel {

    private static final long serialVersionUID = 1L;
    static final int TOTAL_COLUNAS = 4;
    private static final ConfiguracaoAmbiente CONFIGURACAO_INDISPONIVEL =
            new ConfiguracaoAmbiente(null, null, null, null);

    private final ConfiguracaoLeitor configuracaoLeitor;
    private final JLabel valorBancoAv = Form.createLabel("meu banco");

    private final JLabel valorCliente = Form.createLabel("Descricao cliente");

    private final JLabel valorAmbiente = Form.createLabel("Ambiente descrição");

    private final JLabel valorBancoVs = Form.createLabel("Banco de dados VS");

    private SwingWorker<ConfiguracaoAmbiente, Void> leituraConfiguracao;

    PainelIndicadoresConfiguracao(ConfiguracaoLeitor configuracaoLeitor) {
        super(new GridLayout(1, TOTAL_COLUNAS));
        this.configuracaoLeitor = configuracaoLeitor;
        setBackground(FAIXA);
        add(indicador(Form.createLabelTitle("Banco de dados"), valorBancoAv, false));
        add(indicador(Form.createLabelTitle("Cliente AV"), valorCliente, true));
        add(indicador(Form.createLabelTitle("Ambiente"), valorAmbiente, true));
        add(indicador(Form.createLabelTitle("Banco de dados VS"), valorBancoVs, true));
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
                    JOptionPane.showMessageDialog(PainelIndicadoresConfiguracao.this,
                            "Erro ao atualizar a configuração: " + e.getCause().getMessage(),
                            "Configurações", JOptionPane.ERROR_MESSAGE);
                }
                revalidate();
                repaint();
            }
        };
        leituraConfiguracao.execute();
    }

    private void exibirConfiguracao(ConfiguracaoAmbiente configuracao) {
        valorBancoAv.setText(textoIndicador(configuracao.getBancoAv()));
        valorCliente.setText(textoIndicador(configuracao.getCliente()));
        valorAmbiente.setText(textoIndicador(configuracao.getAmbiente()));
        valorBancoVs.setText(textoIndicador(configuracao.getBancoVs()));
    }

    private String textoIndicador(String valor) {
        return valor == null ? "Indisponível" : valor;
    }
}
