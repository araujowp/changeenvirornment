package changeenvironment.ui.swing;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import changeenvironment.infrastructure.config.ReadConf;
import changeenvironment.infrastructure.system.RecycleBin;
import changeenvironment.model.TipoBancoDados;
import changeenvironment.service.TomcatCleaner;

public class Home implements Form {

	private int height;
	private int with;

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


        frame.add(Box.createVerticalGlue());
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

	@Override
	public void configControls(JFrame frame) {
		byte bankNumber;
		
		ReadConf readConf = new ReadConf("C:/visualmix/config/vm_av_adm.conf");
		bankNumber = Byte.valueOf(readConf.getTag("DEFAULT.TIPOCONEXAO"));
		labelBancoDesc.setText(TipoBancoDados.getById(bankNumber).name());
		
        labelClienteDesc.setText(readConf.getTag("CLIENTE"));

        labelEnvironmentDesc.setText(readConf.getTag("AMBIENTE"));
        
        readConf = new ReadConf("C:/visualmix/config/VM_VisualStore_Adm.conf");
        bankNumber = Byte.valueOf(readConf.getTag("DEFAULT.TIPOCONEXAO"));
        labelBancoVSDesc.setText(TipoBancoDados.getById(bankNumber).name());
		frame.revalidate();
		frame.repaint();
	}

	@Override
	public JFrame getFrame() {
		
		JFrame frame = new JFrame("Change Environment");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLayout(new BoxLayout(frame.getContentPane(), BoxLayout.Y_AXIS));
		addControls(frame);
		configControls(frame);
		frame.setSize(with, height);
		return frame;
	}

}
