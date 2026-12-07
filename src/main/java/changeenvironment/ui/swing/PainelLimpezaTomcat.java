package changeenvironment.ui.swing;

import static changeenvironment.ui.swing.Home.AZUL;
import static changeenvironment.ui.swing.Home.BORDA;
import static changeenvironment.ui.swing.Home.TEXTO;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingWorker;

import changeenvironment.infrastructure.system.RecycleBin;
import changeenvironment.service.TomcatCleaner;

final class PainelLimpezaTomcat extends JPanel {

    private static final long serialVersionUID = 1L;
    private final Map<JCheckBox, Path> arquivosPorCaixa = new LinkedHashMap<>();
    private final JPanel arquivos = new ListaArquivos();
    private final JCheckBox caixaTodos = new JCheckBox();
    private final JLabel status = new JLabel(" ");
    private final JButton botaoLimparTomcat;
    private final JButton botaoAtivar;

    PainelLimpezaTomcat() {
        super(new BorderLayout());

        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(BORDA));
        JLabel titulo = new JLabel("Tomcat");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        titulo.setForeground(Color.WHITE);
        JPanel faixaTitulo = new JPanel(new BorderLayout(6, 0));
        faixaTitulo.setBackground(AZUL);
        faixaTitulo.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        faixaTitulo.add(caixaTodos, BorderLayout.WEST);
        faixaTitulo.add(titulo, BorderLayout.CENTER);
        add(faixaTitulo, BorderLayout.NORTH);

        arquivos.setLayout(new BoxLayout(arquivos, BoxLayout.Y_AXIS));
        arquivos.setBackground(Color.WHITE);
        arquivos.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JScrollPane lista = new JScrollPane(arquivos);
        lista.setBorder(BorderFactory.createEmptyBorder());
        lista.setPreferredSize(new Dimension(0, 220));
        JLabel nome = new JLabel("Nome");
        JLabel tipo = new JLabel("Tipo", JLabel.CENTER);
        nome.setFont(nome.getFont().deriveFont(Font.BOLD));
        tipo.setFont(tipo.getFont().deriveFont(Font.BOLD));
        JPanel cabecalho = criarLinha(nome, tipo);
        cabecalho.setOpaque(true);
        cabecalho.setBackground(Color.WHITE);
        cabecalho.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDA),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        lista.setColumnHeaderView(cabecalho);
        add(lista, BorderLayout.CENTER);

        caixaTodos.setOpaque(false);
        caixaTodos.setToolTipText("Selecionar ou desmarcar todos os arquivos");
        caixaTodos.getAccessibleContext().setAccessibleName("Selecionar ou desmarcar todos os arquivos");
        caixaTodos.addActionListener(e -> {
            boolean selecionado = caixaTodos.isSelected();
            arquivosPorCaixa.keySet().forEach(caixa -> caixa.setSelected(selecionado));
        });
        status.setForeground(TEXTO);
        status.addPropertyChangeListener("text", e -> status.setToolTipText(status.getText()));
        botaoLimparTomcat = Form.criarBotao("Limpar", e -> limparMarcados());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        rodape.setOpaque(false);
        rodape.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDA));
        rodape.add(botaoLimparTomcat);
        botaoAtivar = Form.criarBotao("Ativar", e -> ativarMarcados());
        rodape.add(botaoAtivar);
        JPanel acoes = new JPanel(new BorderLayout());
        acoes.setOpaque(false);
        acoes.add(rodape, BorderLayout.NORTH);
        status.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        acoes.add(status, BorderLayout.SOUTH);
        add(acoes, BorderLayout.SOUTH);
        carregarArquivos(null);
    }

    private void carregarArquivos(String mensagem) {
        arquivosPorCaixa.clear();
        arquivos.removeAll();
        arquivos.revalidate();
        arquivos.repaint();
        caixaTodos.setSelected(false);
        caixaTodos.setEnabled(false);
        botaoLimparTomcat.setEnabled(false);
        botaoAtivar.setEnabled(false);
        status.setText("Carregando arquivos...");

        new SwingWorker<List<Path>, Void>() {
            @Override
            protected List<Path> doInBackground() throws IOException {
                return TomcatCleaner.listarArquivosDeploy();
            }

            @Override
            protected void done() {
                try {
                    List<Path> encontrados = get();
                    for (Path arquivo : encontrados) {
                        adicionarArquivo(arquivo);
                    }
                    arquivos.revalidate();
                    arquivos.repaint();
                    caixaTodos.setEnabled(!encontrados.isEmpty());
                    status.setText(mensagem != null ? mensagem
                            : encontrados.isEmpty() ? "Nenhum arquivo de deploy encontrado." : " ");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    status.setText("Listagem interrompida.");
                } catch (ExecutionException e) {
                    status.setText("Falha ao listar webapps: " + e.getCause().getMessage());
                }
            }
        }.execute();
    }

    private void adicionarArquivo(Path arquivo) {
        String nomeCompleto = arquivo.getFileName().toString();
        int ponto = nomeCompleto.lastIndexOf('.');
        String extensao = nomeCompleto.substring(ponto + 1).toUpperCase(Locale.ROOT);
        JCheckBox caixa = new JCheckBox(nomeCompleto.substring(0, ponto));
        caixa.setToolTipText(nomeCompleto);
        caixa.setOpaque(false);
        caixa.setForeground(TEXTO);
        arquivosPorCaixa.put(caixa, arquivo);
        JLabel tipo = new JLabel("WAR_X".equals(extensao) ? "X" : extensao.substring(0, 1), JLabel.CENTER);
        String descricaoTipo = "." + nomeCompleto.substring(ponto + 1);
        tipo.setToolTipText(descricaoTipo);
        tipo.getAccessibleContext().setAccessibleName(descricaoTipo);
        JPanel linha = criarLinha(caixa, tipo);
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, linha.getPreferredSize().height));
        arquivos.add(linha);
        arquivos.add(Box.createVerticalStrut(4));
        caixa.addItemListener(e -> {
            caixaTodos.setSelected(arquivosPorCaixa.keySet().stream().allMatch(JCheckBox::isSelected));
            boolean temSelecao = arquivosPorCaixa.keySet().stream().anyMatch(JCheckBox::isSelected);
            botaoLimparTomcat.setEnabled(temSelecao);
            botaoAtivar.setEnabled(temSelecao);
        });
    }

    private static JPanel criarLinha(JComponent nome, JLabel extensao) {
        JPanel linha = new JPanel(new BorderLayout(8, 0));
        linha.setAlignmentX(LEFT_ALIGNMENT);
        linha.setOpaque(false);
        nome.setForeground(TEXTO);
        extensao.setForeground(TEXTO);
        extensao.setPreferredSize(new Dimension(44, extensao.getPreferredSize().height));
        linha.add(nome, BorderLayout.CENTER);
        linha.add(extensao, BorderLayout.EAST);
        return linha;
    }

    private static final class ListaArquivos extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle areaVisivel, int orientacao, int direcao) {
            return getFontMetrics(getFont()).getHeight();
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle areaVisivel, int orientacao, int direcao) {
            return areaVisivel.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private List<Path> arquivosSelecionados() {
        return arquivosPorCaixa.entrySet().stream()
                .filter(controle -> controle.getKey().isSelected())
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());
    }

    private void ativarMarcados() {
        List<Path> selecionados = arquivosSelecionados();
        boolean temTipoInvalido = selecionados.stream().anyMatch(arquivo ->
                !arquivo.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".war_x"));
        if (temTipoInvalido) {
            status.setText("Selecione apenas arquivos do tipo X.");
            return;
        }

        bloquearControles();
        status.setText("Ativando arquivos...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws IOException {
                TomcatCleaner.ativarArquivosDeploy(selecionados);
                return null;
            }

            @Override
            protected void done() {
                String resultado;
                try {
                    get();
                    resultado = "Ativação finalizada.";
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    resultado = "Ativação interrompida.";
                } catch (ExecutionException e) {
                    Throwable falha = e.getCause();
                    resultado = falha instanceof FileAlreadyExistsException
                            ? "Conflito no arquivo de destino: " + falha.getMessage()
                            : "Erro durante a ativação: " + falha.getMessage();
                    if (falha.getSuppressed().length > 0) {
                        resultado += " Não foi possível desfazer todas as cópias.";
                    }
                    JOptionPane.showMessageDialog(PainelLimpezaTomcat.this, resultado,
                            "Ativação do Tomcat", JOptionPane.WARNING_MESSAGE);
                }
                carregarArquivos(resultado);
            }
        }.execute();
    }

    private void bloquearControles() {
        caixaTodos.setEnabled(false);
        arquivosPorCaixa.keySet().forEach(caixa -> caixa.setEnabled(false));
        botaoLimparTomcat.setEnabled(false);
        botaoAtivar.setEnabled(false);
    }

    private void limparMarcados() {
        List<Path> selecionados = arquivosSelecionados();

        bloquearControles();
        status.setText("Limpando...");
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws IOException, InterruptedException {
                for (Path arquivo : selecionados) {
                    TomcatCleaner.limparArquivoDeploy(arquivo);
                }
                return RecycleBin.clean();
            }

            @Override
            protected void done() {
                String resultado;
                try {
                    resultado = get() ? "Limpeza finalizada. Lixeira esvaziada."
                            : "Limpeza finalizada. Falha ao esvaziar a lixeira.";
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    resultado = "Limpeza interrompida.";
                } catch (ExecutionException e) {
                    resultado = "Erro durante a limpeza: " + e.getCause().getMessage();
                }
                carregarArquivos(resultado);
            }
        }.execute();
    }
}

