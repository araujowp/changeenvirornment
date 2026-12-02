package changeenvironment.ui.swing;

import static changeenvironment.ui.swing.Home.AZUL;
import static changeenvironment.ui.swing.Home.BORDA;
import static changeenvironment.ui.swing.Home.TEXTO;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

import changeenvironment.infrastructure.system.RecycleBin;
import changeenvironment.service.TomcatCleaner;

final class PainelLimpezaTomcat extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final List<String> SERVICOS_TOMCAT = List.of(
            "vm_av_adm",
            "vm_clientes_adm",
            "vm_interacao_ws",
            "vm_sapintegracao_adm",
            "vm_conveniointegra_adm",
            "vm_credito_adm",
            "vm_av_ws",
            "vm_visualstore_adm");

    private final JCheckBox checkBoxTodos = new JCheckBox("Todos");
    private final Map<JCheckBox, String> servicosPorCaixa = new LinkedHashMap<>();
    private final JButton btnLimparToncat = new JButton("Limpar Tomcat");

    PainelLimpezaTomcat() {
        super(new BorderLayout());

        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(BORDA));
        JLabel titulo = new JLabel("Limpeza do Tomcat");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        titulo.setForeground(Color.WHITE);
        titulo.setBackground(AZUL);
        titulo.setOpaque(true);
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        add(titulo, BorderLayout.NORTH);

        JPanel servicos = new JPanel();
        servicos.setLayout(new BoxLayout(servicos, BoxLayout.Y_AXIS));
        servicos.setOpaque(false);
        servicos.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        for (String servico : SERVICOS_TOMCAT) {
            JCheckBox caixa = new JCheckBox(servico);
            servicosPorCaixa.put(caixa, servico);
            caixa.setOpaque(false);
            caixa.setForeground(TEXTO);
            servicos.add(caixa);
            servicos.add(Box.createVerticalStrut(4));
            caixa.addItemListener(e -> checkBoxTodos.setSelected(
                    servicosPorCaixa.keySet().stream().allMatch(JCheckBox::isSelected)));
        }
        add(servicos, BorderLayout.CENTER);

        checkBoxTodos.setOpaque(false);
        checkBoxTodos.setForeground(TEXTO);
        checkBoxTodos.addActionListener(e -> {
            boolean selecionado = checkBoxTodos.isSelected();
            servicosPorCaixa.keySet().forEach(caixa -> caixa.setSelected(selecionado));
        });
        JLabel status = new JLabel(" ");
        status.setForeground(TEXTO);
        status.addPropertyChangeListener("text", e -> status.setToolTipText(status.getText()));
        btnLimparToncat.addActionListener(e -> limparMarcados(status));
        btnLimparToncat.setForeground(AZUL);
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        rodape.setOpaque(false);
        rodape.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDA));
        rodape.add(checkBoxTodos);
        rodape.add(btnLimparToncat);
        JPanel acoes = new JPanel(new BorderLayout());
        acoes.setOpaque(false);
        acoes.add(rodape, BorderLayout.NORTH);
        status.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        acoes.add(status, BorderLayout.SOUTH);
        add(acoes, BorderLayout.SOUTH);
    }

    private void limparMarcados(JLabel status) {
        List<String> servicos = servicosPorCaixa.entrySet().stream()
                .filter(controle -> controle.getKey().isSelected())
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());

        btnLimparToncat.setEnabled(false);
        status.setText("Limpando...");
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws IOException, InterruptedException {
                servicos.forEach(TomcatCleaner::limparDeploy);
                return RecycleBin.clean();
            }

            @Override
            protected void done() {
                try {
                    String resumo = servicos.isEmpty() ? "Nenhum serviço selecionado." : "Limpeza do Tomcat finalizada.";
                    String lixeira = get() ? "Lixeira esvaziada." : "Falha ao esvaziar a lixeira.";
                    status.setText(resumo + " " + lixeira);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    status.setText("Limpeza interrompida.");
                } catch (ExecutionException e) {
                    status.setText("Erro durante a limpeza: " + e.getCause().getMessage());
                } finally {
                    btnLimparToncat.setEnabled(true);
                }
            }
        }.execute();
    }
}
