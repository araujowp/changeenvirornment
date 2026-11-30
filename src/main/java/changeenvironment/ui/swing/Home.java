package changeenvironment.ui.swing;

import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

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
	JLabel labelTodos = Form.createLabel("Selecionar todos");
	
private Map<JCheckBox, JLabel> controlesMap = new LinkedHashMap<>();
JButton btnLimparToncat = new JButton("Limpar Tomcat");

	@Override
	public void addControls(JFrame frame) {
		
		frame.add(Box.createVerticalStrut(20));
		JPanel linha1 = Form.addLine();
		linha1.add(labelBanco);
		linha1.add(Box.createHorizontalStrut(40));
		linha1.add(labelBancoDesc);
        frame.add(linha1);
        //frame.add(Box.createVerticalStrut(15));
        
        JPanel linha2 = Form.addLine();
        linha2.add(labelCliente);
        linha2.add(Box.createHorizontalStrut(40));
        linha2.add(labelClienteDesc);
        frame.add(linha2);
        //frame.add(Box.createVerticalStrut(15));
        
        JPanel linha3 = Form.addLine();
        linha3.add(labelEnvironment);
        linha3.add(Box.createHorizontalStrut(40));
        linha3.add(labelEnvironmentDesc);
        frame.add(linha3);
        //frame.add(Box.createVerticalStrut(15));
        
        JPanel linha4 = Form.addLine();
        linha4.add(labelBancoVS);
        linha4.add(Box.createHorizontalStrut(40));
        linha4.add(labelBancoVSDesc);
        frame.add(linha4);
		System.out.println("pulei a linha");
        frame.add(Box.createVerticalStrut(15));

        JPanel linha5 = Form.addLine(25);
        linha5.add(Box.createHorizontalStrut(10));
        linha5.add(checkBoxVmAvAdm);
        linha5.add(labelVmAvAdm);

        linha5.add(Box.createHorizontalStrut(10));
        linha5.add(checkBoxVmClientesAdm);
        linha5.add(labelVmClientesAdm);
        
		linha5.add(Box.createHorizontalStrut(10));
        linha5.add(checkBoxVmMobile);
        linha5.add(labelVmMobile);

		linha5.add(Box.createHorizontalStrut(10));
        linha5.add(checkBoxVmSapintegracao);
        linha5.add(labelVmSapintegracao);
		
		linha5.add(Box.createHorizontalStrut(10));
        linha5.add(checkBoxVmConveniointegraAdm);
        linha5.add(labelVmConveniointegraAdm);
		
		linha5.add(Box.createHorizontalStrut(10));
        linha5.add(checkBoxVmCreditoAdm);
        linha5.add(labelVmCreditoAdm);
		
		linha5.add(Box.createHorizontalStrut(10));
        linha5.add(checkBoxVmAvWs);
        linha5.add(labelVmAvWs);
		
		linha5.add(Box.createHorizontalStrut(10));
        linha5.add(checkBoxVmVisualstoreAdm);
        linha5.add(labelVmVisualstoreAdm);

        frame.add(linha5);
        
        // Vincula os checkboxes às suas descrições
        controlesMap.put(checkBoxVmAvAdm, labelVmAvAdm);
        controlesMap.put(checkBoxVmClientesAdm, labelVmClientesAdm);
        controlesMap.put(checkBoxVmMobile, labelVmMobile);
        controlesMap.put(checkBoxVmSapintegracao, labelVmSapintegracao);
        controlesMap.put(checkBoxVmConveniointegraAdm, labelVmConveniointegraAdm);
        controlesMap.put(checkBoxVmCreditoAdm, labelVmCreditoAdm);
        controlesMap.put(checkBoxVmAvWs, labelVmAvWs);
        controlesMap.put(checkBoxVmVisualstoreAdm, labelVmVisualstoreAdm);

        // Adiciona o botão em uma nova linha
        frame.add(Box.createVerticalStrut(20));
        JPanel linha6 = Form.addLine();
        linha6.add(Box.createHorizontalStrut(10));
        checkBoxTodos.getAccessibleContext().setAccessibleName(labelTodos.getText());
        labelTodos.setLabelFor(checkBoxTodos);
        checkBoxTodos.addActionListener(e -> {
            boolean selecionado = checkBoxTodos.isSelected();
            controlesMap.keySet().forEach(checkBox -> checkBox.setSelected(selecionado));
        });
        controlesMap.keySet().forEach(checkBox -> checkBox.addItemListener(e ->
                checkBoxTodos.setSelected(controlesMap.keySet().stream().allMatch(JCheckBox::isSelected))));
        linha6.add(checkBoxTodos);
        linha6.add(labelTodos);
        linha6.add(Box.createHorizontalStrut(10));
        btnLimparToncat.addActionListener(e -> limparMarcados());
        linha6.add(btnLimparToncat);
        frame.add(linha6);

        frame.add(Box.createVerticalStrut(10));
        adicionarControlesDeCopia(frame);

        frame.add(Box.createVerticalGlue());
	}

    private void adicionarControlesDeCopia(JFrame frame) {
        JList<Path> origens = new JList<>();
        origens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        origens.setVisibleRowCount(15);
        DefaultListCellRenderer renderizador = new DefaultListCellRenderer();
        origens.setCellRenderer((lista, pasta, indice, selecionado, foco) ->
                renderizador.getListCellRendererComponent(lista, pasta.getFileName(), indice, selecionado, foco));
        origens.setPrototypeCellValue(Path.of("VMIX_HOME-config-pasta-de-origem"));

        JLabel rotuloOrigem = new JLabel();
        rotuloOrigem.setLabelFor(origens);
        JButton atualizar = new JButton("Atualizar pastas");
        JButton voltar = new JButton("Voltar");
        voltar.setEnabled(false);
        JPanel linhaOrigem = Form.addLine(28);
        linhaOrigem.add(rotuloOrigem);
        linhaOrigem.add(Box.createHorizontalStrut(10));
        linhaOrigem.add(atualizar);
        linhaOrigem.add(Box.createHorizontalStrut(10));
        linhaOrigem.add(voltar);
        frame.add(linhaOrigem);
        frame.add(new JScrollPane(origens));

        JLabel rotuloDestino = new JLabel();
        try {
            rotuloDestino.setText("Destino em " + configuracaoCopiador.caminhoDestino());
        } catch (IOException e) {
            rotuloDestino.setText("Destino indisponível. " + e.getMessage());
        }
        rotuloDestino.setToolTipText(rotuloDestino.getText());
        JButton copiar = new JButton("Copiar arquivos .conf");
        copiar.setEnabled(false);
        JPanel linhaDestino = Form.addLine(30);
        linhaDestino.add(rotuloDestino);
        linhaDestino.add(Box.createHorizontalStrut(10));
        linhaDestino.add(copiar);
        frame.add(linhaDestino);

        JLabel status = new JLabel(" ");
        JPanel linhaStatus = Form.addLine(22);
        linhaStatus.add(status);
        frame.add(linhaStatus);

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
    }

    private Path pastaAberta;

    private void carregarOrigens(JList<Path> origens, JLabel rotuloOrigem, JButton atualizar, JButton voltar,
            JLabel status, Path pasta) {
        pastaAberta = pasta;
        rotuloOrigem.setText(pasta == null ? "Clientes em VMIX_HOME\\config"
                : "Ambientes do cliente " + pasta.getFileName());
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

	private void limparMarcados() {
			boolean algumMarcado = false;
			
			for (Map.Entry<JCheckBox, JLabel> entry : controlesMap.entrySet()) {
				if (entry.getKey().isSelected()) {
					System.out.println("- " + entry.getValue().getText());
					algumMarcado = true;
					TomcatCleaner.limparDeploy(entry.getValue().getText());
				}
			}
			
			if (!algumMarcado) {
				System.out.println("Nenhum controle selecionado.");
			}
			
			System.out.println("iniciando limpeza.");				
			try {
				if (RecycleBin.clean()) {
					System.out.println("Lixeira limpa.");				
				}else {
					System.out.println("Não foi possivel limpar a lixeira.");
				}
			} catch (IOException | InterruptedException e) {
				System.out.println("Falha ao limpar a lixeira.");				
				e.printStackTrace();
			}
			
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
		frame.setLayout(new BoxLayout(frame.getContentPane(), BoxLayout.Y_AXIS));
		addControls(frame);
		configControls(frame);
		frame.pack();
		frame.setMinimumSize(frame.getSize());
		frame.setSize(Math.max(with, frame.getWidth()), Math.max(height, frame.getHeight()));
		return frame;
	}

}
