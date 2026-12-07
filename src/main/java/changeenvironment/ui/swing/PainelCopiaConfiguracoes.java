package changeenvironment.ui.swing;

import static changeenvironment.ui.swing.Home.AZUL;
import static changeenvironment.ui.swing.Home.BORDA;
import static changeenvironment.ui.swing.Home.FAIXA;
import static changeenvironment.ui.swing.Home.TEXTO;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;

import changeenvironment.service.ConfiguracaoCopiador;

final class PainelCopiaConfiguracoes extends JPanel {

    private static final long serialVersionUID = 1L;
    private final ConfiguracaoCopiador configuracaoCopiador;
    private final Runnable aoConcluirCopia;
    private final JList<Path> origens = new JList<>();
    private final JLabel rotuloOrigem = new JLabel();
    private final JButton botaoAtualizar;
    private final JButton botaoVoltar;
    private final JButton botaoCopiar;
    private Path pastaAberta;

    PainelCopiaConfiguracoes(ConfiguracaoCopiador configuracaoCopiador, Runnable aoConcluirCopia) {
        super(new BorderLayout(0, 10));
        this.configuracaoCopiador = configuracaoCopiador;
        this.aoConcluirCopia = aoConcluirCopia;
        setOpaque(false);

        origens.setFont(origens.getFont().deriveFont(14f));
        origens.setBackground(Color.WHITE);
        origens.setForeground(TEXTO);
        origens.setSelectionBackground(AZUL);
        origens.setSelectionForeground(Color.WHITE);
        origens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        origens.setVisibleRowCount(15);
        DefaultListCellRenderer renderizador = new DefaultListCellRenderer();
        origens.setCellRenderer((lista, pasta, indice, selecionado, foco) -> {
            JLabel linha = (JLabel) renderizador.getListCellRendererComponent(
                    lista, pasta.getFileName(), indice, selecionado, foco);
            linha.setBorder(BorderFactory.createCompoundBorder(linha.getBorder(),
                    BorderFactory.createEmptyBorder(3, 10, 3, 10)));
            return linha;
        });
        origens.setPrototypeCellValue(Path.of("VMIX_HOME-config-pasta-de-origem"));

        rotuloOrigem.setFont(rotuloOrigem.getFont().deriveFont(Font.BOLD, 15f));
        rotuloOrigem.setForeground(TEXTO);
        rotuloOrigem.setLabelFor(origens);
        botaoAtualizar = Form.criarBotao("Atualizar pastas", e -> carregarOrigens(pastaAberta));
        botaoVoltar = Form.criarBotao("Voltar", e -> carregarOrigens(null), false);
        botaoVoltar.setEnabled(false);
        JPanel navegacao = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navegacao.setOpaque(false);
        navegacao.add(botaoAtualizar);
        navegacao.add(botaoVoltar);
        JPanel linhaOrigem = new JPanel(new BorderLayout(8, 0));
        linhaOrigem.setOpaque(false);
        linhaOrigem.add(rotuloOrigem, BorderLayout.CENTER);
        linhaOrigem.add(navegacao, BorderLayout.EAST);
        add(linhaOrigem, BorderLayout.NORTH);

        JScrollPane lista = new JScrollPane(origens, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        lista.setBorder(BorderFactory.createLineBorder(BORDA));
        add(lista, BorderLayout.CENTER);

        JLabel rotuloDestino = new JLabel();
        try {
            rotuloDestino.setText("VMIX_HOME: " + configuracaoCopiador.caminhoDestino());
        } catch (IOException e) {
            rotuloDestino.setText("VMIX_HOME");
            javax.swing.SwingUtilities.invokeLater(() -> notificar(
                    "Destino indisponível. " + e.getMessage(), JOptionPane.ERROR_MESSAGE));
        }
        rotuloDestino.setToolTipText(rotuloDestino.getText());
        rotuloDestino.setOpaque(true);
        rotuloDestino.setBackground(FAIXA);
        rotuloDestino.setForeground(TEXTO);
        rotuloDestino.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        botaoCopiar = Form.criarBotao("Copiar .conf", e -> copiarConfiguracoes(origens.getSelectedValue()));
        botaoCopiar.setEnabled(false);
        JButton botaoAbrir = Form.criarBotao("abrir", e -> abrirDestino((JButton) e.getSource()));

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        painelBotoes.setOpaque(false);
        painelBotoes.add(botaoCopiar);
        painelBotoes.add(botaoAbrir);

        JPanel linhaDestino = new JPanel(new BorderLayout(10, 0));
        linhaDestino.setOpaque(false);
        linhaDestino.add(rotuloDestino, BorderLayout.CENTER);
        linhaDestino.add(painelBotoes, BorderLayout.EAST);

        add(linhaDestino, BorderLayout.SOUTH);

        origens.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                botaoCopiar.setEnabled(origens.isEnabled() && pastaAberta != null && origens.getSelectedValue() != null);
            }
        });
        origens.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!origens.isEnabled() || pastaAberta != null || e.getClickCount() != 2
                        || e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }
                int indice = origens.locationToIndex(e.getPoint());
                Rectangle linha = indice < 0 ? null : origens.getCellBounds(indice, indice);
                if (linha != null && linha.contains(e.getPoint())) {
                    carregarOrigens(origens.getModel().getElementAt(indice));
                }
            }
        });
        carregarOrigens(null);
    }

    private void carregarOrigens(Path pasta) {
        pastaAberta = pasta;
        rotuloOrigem.setText(pasta == null ? "Clientes"
                : "Ambientes " + pasta.getFileName());
        botaoAtualizar.setEnabled(false);
        botaoVoltar.setEnabled(false);
        origens.clearSelection();
        origens.setEnabled(false);
        new SwingWorker<List<Path>, Void>() {
            @Override
            protected List<Path> doInBackground() throws IOException {
                return pasta == null ? configuracaoCopiador.listarPastas() : configuracaoCopiador.listarSubpastas(pasta);
            }

            @Override
            protected void done() {
                try {
                    List<Path> pastas = get();
                    origens.setListData(pastas.toArray(new Path[0]));
                    if (pastas.isEmpty()) {
                        notificar(pasta == null ? "Nenhum cliente encontrado." : "Nenhum ambiente encontrado.",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        origens.ensureIndexIsVisible(0);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    notificar("Carregamento interrompido.", JOptionPane.WARNING_MESSAGE);
                } catch (ExecutionException e) {
                    origens.setListData(new Path[0]);
                    notificar("Erro ao listar pastas. " + e.getCause().getMessage(), JOptionPane.ERROR_MESSAGE);
                } finally {
                    origens.setEnabled(true);
                    botaoAtualizar.setEnabled(true);
                    botaoVoltar.setEnabled(pasta != null);
                }
            }
        }.execute();
    }

    private void abrirDestino(JButton botaoAbrir) {
        botaoAbrir.setEnabled(false);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                Path destino = configuracaoCopiador.caminhoDestino();
                if (!Files.isDirectory(destino)) {
                    throw new IOException("Pasta de destino não encontrada.");
                }
                if (!Desktop.isDesktopSupported()
                        || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                    throw new IOException("Abertura de pastas não suportada.");
                }
                Desktop.getDesktop().open(destino.toFile());
                return "Pasta de destino aberta.";
            }

            @Override
            protected void done() {
                try {
                    notificar(get(), JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    notificar("Abertura da pasta interrompida.", JOptionPane.WARNING_MESSAGE);
                } catch (ExecutionException e) {
                    notificar("Erro ao abrir pasta de destino: " + e.getCause().getMessage(),
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    botaoAbrir.setEnabled(true);
                }
            }
        }.execute();
    }

    private void copiarConfiguracoes(Path origem) {
        origens.setEnabled(false);
        botaoAtualizar.setEnabled(false);
        botaoVoltar.setEnabled(false);
        botaoCopiar.setEnabled(false);
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws IOException {
                return configuracaoCopiador.copiar(origem);
            }

            @Override
            protected void done() {
                try {
                    int copiados = get();
                    String mensagem = copiados == 0 ? "Nenhum arquivo .conf encontrado na pasta de origem."
                            : copiados + " arquivo(s) .conf copiado(s) para a pasta de destino.";
                    notificar(mensagem, JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    notificar("Cópia interrompida.", JOptionPane.WARNING_MESSAGE);
                } catch (ExecutionException e) {
                    notificar("Erro ao copiar configurações. " + e.getCause().getMessage(),
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    aoConcluirCopia.run();
                    origens.setEnabled(true);
                    botaoAtualizar.setEnabled(true);
                    botaoVoltar.setEnabled(true);
                    botaoCopiar.setEnabled(origens.getSelectedValue() != null);
                }
            }
        }.execute();
    }

    private void notificar(String mensagem, int tipo) {
        JOptionPane.showMessageDialog(this, mensagem, "Configurações", tipo);
    }
}
