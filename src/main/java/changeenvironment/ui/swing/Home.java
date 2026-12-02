package changeenvironment.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
import javax.swing.DefaultListCellRenderer;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;

import changeenvironment.infrastructure.config.ReadConf;
import changeenvironment.infrastructure.system.RecycleBin;
import changeenvironment.model.TipoBancoDados;
import changeenvironment.service.ConfiguracaoCopiador;
import changeenvironment.service.TomcatCleaner;

public class Home implements Form {

	private int height;
	private int with;
	private final ConfiguracaoCopiador configuracaoCopiador = new ConfiguracaoCopiador();

	public Home(int with, int height) {
		this.with = with;
		this.height = height;		
	}
	
	JLabel labelBanco = Form.createLabelTitle("Banco de dados");
	JLabel labelBancoDesc = Form.createLabel("meu banco");
	
	JLabel labelCliente = Form.createLabelTitle("Cliente AV");
	JLabel labelClienteDesc = Form.createLabel("Descricao cliente");

	JLabel labelEnvironment = Form.createLabelTitle("Ambiente");
	JLabel labelEnvironmentDesc = Form.createLabel("Ambiente descrição");

	JLabel labelBancoVS = Form.createLabelTitle("Banco de dados VS");
	JLabel labelBancoVSDesc = Form.createLabel("Banco de dados VS");

	JCheckBox checkBoxVmAvAdm = new JCheckBox();
	JLabel labelVmAvAdm = Form.createLabel("vm_av_adm");
	
	JCheckBox checkBoxVmClientesAdm = new JCheckBox();
	JLabel labelVmClientesAdm = Form.createLabel("vm_clientes_adm");
	
	JCheckBox checkBoxVmMobile = new JCheckBox();
	JLabel labelVmMobile = Form.createLabel("vm_interacao_ws");

	JCheckBox checkBoxVmSapintegracao = new JCheckBox();
	JLabel labelVmSapintegracao = Form.createLabel("vm_sapintegracao_adm");
	
	JCheckBox checkBoxVmConveniointegraAdm = new JCheckBox();
	JLabel labelVmConveniointegraAdm = Form.createLabel("vm_conveniointegra_adm");

	JCheckBox checkBoxVmCreditoAdm = new JCheckBox();
	JLabel labelVmCreditoAdm = Form.createLabel("vm_credito_adm");
	
	JCheckBox checkBoxVmAvWs = new JCheckBox();
	JLabel labelVmAvWs = Form.createLabel("vm_av_ws");
	
	JCheckBox checkBoxVmVisualstoreAdm = new JCheckBox();
	JLabel labelVmVisualstoreAdm = Form.createLabel("vm_visualstore_adm");

	JCheckBox checkBoxTodos = new JCheckBox();
	JLabel labelTodos = Form.createLabel("Todos");
	
private Map<JCheckBox, JLabel> controlesMap = new LinkedHashMap<>();
JButton btnLimparToncat = new JButton("Limpar Tomcat");

    private static final Color FUNDO = new Color(0xF4F6F8);
    private static final Color FAIXA = new Color(0xE7EFF5);
    private static final Color BORDA = new Color(0xD2DCE4);
    private static final Color TEXTO = new Color(0x233442);
    private static final Color AZUL = new Color(0x075A80);

    @Override
    public void addControls(JFrame frame) {
        JPanel conteudo = new JPanel(new BorderLayout(0, 16));
        conteudo.setBackground(FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel configuracao = new JPanel(new GridLayout(1, 4));
        configuracao.setBackground(FAIXA);
        configuracao.add(indicador(labelBanco, labelBancoDesc, false));
        configuracao.add(indicador(labelCliente, labelClienteDesc, true));
        configuracao.add(indicador(labelEnvironment, labelEnvironmentDesc, true));
        configuracao.add(indicador(labelBancoVS, labelBancoVSDesc, true));
        conteudo.add(configuracao, BorderLayout.NORTH);

        JPanel operacoes = new JPanel(new BorderLayout(16, 0));
        operacoes.setOpaque(false);
        operacoes.add(painelDeCopia(frame), BorderLayout.CENTER);
        operacoes.add(painelTomcat(), BorderLayout.EAST);
        conteudo.add(operacoes, BorderLayout.CENTER);
        frame.setContentPane(conteudo);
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

    private JPanel painelTomcat() {
        controlesMap.put(checkBoxVmAvAdm, labelVmAvAdm);
        controlesMap.put(checkBoxVmClientesAdm, labelVmClientesAdm);
        controlesMap.put(checkBoxVmMobile, labelVmMobile);
        controlesMap.put(checkBoxVmSapintegracao, labelVmSapintegracao);
        controlesMap.put(checkBoxVmConveniointegraAdm, labelVmConveniointegraAdm);
        controlesMap.put(checkBoxVmCreditoAdm, labelVmCreditoAdm);
        controlesMap.put(checkBoxVmAvWs, labelVmAvWs);
        controlesMap.put(checkBoxVmVisualstoreAdm, labelVmVisualstoreAdm);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createLineBorder(BORDA));
        JLabel titulo = new JLabel("Limpeza do Tomcat");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        titulo.setForeground(Color.WHITE);
        titulo.setBackground(AZUL);
        titulo.setOpaque(true);
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        painel.add(titulo, BorderLayout.NORTH);

        JPanel servicos = new JPanel();
        servicos.setLayout(new BoxLayout(servicos, BoxLayout.Y_AXIS));
        servicos.setOpaque(false);
        servicos.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        controlesMap.forEach((caixa, rotulo) -> {
            caixa.setText(rotulo.getText());
            caixa.setOpaque(false);
            caixa.setForeground(TEXTO);
            servicos.add(caixa);
            servicos.add(Box.createVerticalStrut(4));
            caixa.addItemListener(e -> checkBoxTodos.setSelected(
                    controlesMap.keySet().stream().allMatch(JCheckBox::isSelected)));
        });
        painel.add(servicos, BorderLayout.CENTER);

        checkBoxTodos.setText(labelTodos.getText());
        checkBoxTodos.setOpaque(false);
        checkBoxTodos.setForeground(TEXTO);
        checkBoxTodos.addActionListener(e -> {
            boolean selecionado = checkBoxTodos.isSelected();
            controlesMap.keySet().forEach(caixa -> caixa.setSelected(selecionado));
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
        painel.add(acoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel painelDeCopia(JFrame frame) {
        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setOpaque(false);

        JList<Path> origens = new JList<>();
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

        JLabel rotuloOrigem = new JLabel("Clientes em VMIX_HOME\\config");
        rotuloOrigem.setFont(rotuloOrigem.getFont().deriveFont(Font.BOLD, 15f));
        rotuloOrigem.setForeground(TEXTO);
        rotuloOrigem.setLabelFor(origens);
        JButton atualizar = new JButton("Atualizar pastas");
        JButton voltar = new JButton("Voltar");
        voltar.setEnabled(false);
        atualizar.setForeground(AZUL);
        JPanel navegacao = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navegacao.setOpaque(false);
        navegacao.add(atualizar);
        navegacao.add(voltar);
        JPanel linhaOrigem = new JPanel(new BorderLayout(8, 0));
        linhaOrigem.setOpaque(false);
        linhaOrigem.add(rotuloOrigem, BorderLayout.CENTER);
        linhaOrigem.add(navegacao, BorderLayout.EAST);
        painel.add(linhaOrigem, BorderLayout.NORTH);

        JScrollPane lista = new JScrollPane(origens, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        lista.setBorder(BorderFactory.createLineBorder(BORDA));
        painel.add(lista, BorderLayout.CENTER);

        JLabel rotuloDestino = new JLabel();
        try {
            rotuloDestino.setText("VMIX_HOME: " + configuracaoCopiador.caminhoDestino());
        } catch (IOException e) {
            rotuloDestino.setText("Destino indisponível. " + e.getMessage());
        }
        rotuloDestino.setToolTipText(rotuloDestino.getText());
        rotuloDestino.setOpaque(true);
        rotuloDestino.setBackground(FAIXA);
        rotuloDestino.setForeground(TEXTO);
        rotuloDestino.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        JButton copiar = new JButton("Copiar .conf");
        copiar.setForeground(AZUL);
        copiar.setEnabled(false);
        JButton btnAbrir = new JButton("abrir");
        btnAbrir.setForeground(AZUL);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        painelBotoes.setOpaque(false);
        painelBotoes.add(copiar);
        painelBotoes.add(btnAbrir);
        
        JPanel linhaDestino = new JPanel(new BorderLayout(10, 0));
        linhaDestino.setOpaque(false);
        linhaDestino.add(rotuloDestino, BorderLayout.CENTER);
        linhaDestino.add(painelBotoes, BorderLayout.EAST);

        JLabel status = new JLabel(" ");
        status.setForeground(TEXTO);
        status.addPropertyChangeListener("text", e -> status.setToolTipText(status.getText()));
        JPanel rodape = new JPanel(new BorderLayout(0, 8));
        rodape.setOpaque(false);
        rodape.add(linhaDestino, BorderLayout.NORTH);
        rodape.add(status, BorderLayout.SOUTH);
        painel.add(rodape, BorderLayout.SOUTH);

        origens.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                copiar.setEnabled(origens.isEnabled() && pastaAberta != null && origens.getSelectedValue() != null);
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
                    carregarOrigens(origens, rotuloOrigem, atualizar, voltar, status,
                            origens.getModel().getElementAt(indice));
                }
            }
        });
        atualizar.addActionListener(e -> carregarOrigens(origens, rotuloOrigem, atualizar, voltar, status, pastaAberta));
        voltar.addActionListener(e -> carregarOrigens(origens, rotuloOrigem, atualizar, voltar, status, null));
        copiar.addActionListener(e -> copiarConfiguracoes(frame, origens, atualizar, voltar, copiar, status,
                origens.getSelectedValue()));
        carregarOrigens(origens, rotuloOrigem, atualizar, voltar, status, null);
        btnAbrir.addActionListener(e -> abrirDestino(btnAbrir, status));
        return painel;
    }

    private Path pastaAberta;

    private void carregarOrigens(JList<Path> origens, JLabel rotuloOrigem, JButton atualizar, JButton voltar,
            JLabel status, Path pasta) {
        pastaAberta = pasta;
        rotuloOrigem.setText(pasta == null ? "Clientes"
                : "Ambientes " + pasta.getFileName());
        atualizar.setEnabled(false);
        voltar.setEnabled(false);
        origens.clearSelection();
        origens.setEnabled(false);
        status.setText("Carregando pastas de origem...");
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
                        status.setText(pasta == null ? "Nenhum cliente encontrado." : "Nenhum ambiente encontrado.");
                    } else {
                        origens.ensureIndexIsVisible(0);
                        status.setText(pasta == null ? "Dê um duplo clique em um cliente para ver seus ambientes."
                                : "Selecione o ambiente de origem para copiar os arquivos .conf.");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    status.setText("Carregamento interrompido.");
                } catch (ExecutionException e) {
                    origens.setListData(new Path[0]);
                    status.setText("Erro ao listar pastas. " + e.getCause().getMessage());
                } finally {
                    origens.setEnabled(true);
                    atualizar.setEnabled(true);
                    voltar.setEnabled(pasta != null);
                }
            }
        }.execute();
    }

    private void abrirDestino(JButton botaoAbrir, JLabel status) {
        botaoAbrir.setEnabled(false);
        status.setText("Abrindo pasta de destino...");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws IOException {
                Path destino = configuracaoCopiador.caminhoDestino();
                if (!Files.isDirectory(destino)) {
                    return "Pasta de destino não encontrada.";
                }
                if (!Desktop.isDesktopSupported()
                        || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                    return "Abertura de pastas não suportada.";
                }
                Desktop.getDesktop().open(destino.toFile());
                return "Pasta de destino aberta.";
            }

            @Override
            protected void done() {
                try {
                    status.setText(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    status.setText("Abertura da pasta interrompida.");
                } catch (ExecutionException e) {
                    status.setText("Erro ao abrir pasta de destino: " + e.getCause().getMessage());
                } finally {
                    botaoAbrir.setEnabled(true);
                }
            }
        }.execute();
    }
    
    private void copiarConfiguracoes(JFrame frame, JList<Path> origens, JButton atualizar, JButton voltar,
            JButton copiar, JLabel status, Path origem) {
        origens.setEnabled(false);
        atualizar.setEnabled(false);
        voltar.setEnabled(false);
        copiar.setEnabled(false);
        status.setText("Copiando arquivos .conf...");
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
                    status.setText(mensagem);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    status.setText("Cópia interrompida.");
                } catch (ExecutionException e) {
                    status.setText("Erro ao copiar configurações. " + e.getCause().getMessage());
                } finally {
                    configControls(frame);
                    origens.setEnabled(true);
                    atualizar.setEnabled(true);
                    voltar.setEnabled(true);
                    copiar.setEnabled(origens.getSelectedValue() != null);
                }
            }
        }.execute();
    }

    private void limparMarcados(JLabel status) {
        List<String> servicos = controlesMap.entrySet().stream()
                .filter(controle -> controle.getKey().isSelected())
                .map(controle -> controle.getValue().getText())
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

    private SwingWorker<String[], Void> leituraConfiguracao;

    @Override
    public void configControls(JFrame frame) {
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
                frame.revalidate();
                frame.repaint();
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

	@Override
	public JFrame getFrame() {
		
		JFrame frame = new JFrame("Change Environment");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		addControls(frame);
		configControls(frame);
		frame.pack();
		Dimension tamanho = frame.getSize();
		frame.setMinimumSize(new Dimension(Math.max(920, tamanho.width), tamanho.height));
		frame.setSize(Math.max(with, frame.getMinimumSize().width), Math.max(height, tamanho.height));
		return frame;
	}

}
