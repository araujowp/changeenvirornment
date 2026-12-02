package changeenvironment.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

import changeenvironment.service.ConfiguracaoCopiador;
import changeenvironment.service.ConfiguracaoLeitor;

public class Home implements Form {

    private static final Color FUNDO = new Color(0xF4F6F8);
    static final Color FAIXA = new Color(0xE7EFF5);
    static final Color BORDA = new Color(0xD2DCE4);
    static final Color TEXTO = new Color(0x233442);
    static final Color AZUL = new Color(0x075A80);

    private final int width;
    private final int height;
    private PainelIndicadoresConfiguracao indicadores;

    public Home(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public void addControls(JFrame frame) {
        JPanel conteudo = new JPanel(new BorderLayout(0, 16));
        conteudo.setBackground(FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        ConfiguracaoCopiador configuracaoCopiador = new ConfiguracaoCopiador();
        indicadores = new PainelIndicadoresConfiguracao(new ConfiguracaoLeitor(configuracaoCopiador));
        conteudo.add(indicadores, BorderLayout.NORTH);

        JPanel operacoes = new JPanel(new BorderLayout(16, 0));
        operacoes.setOpaque(false);
        operacoes.add(new PainelCopiaConfiguracoes(configuracaoCopiador, indicadores::atualizar),
                BorderLayout.CENTER);
        operacoes.add(new PainelLimpezaTomcat(), BorderLayout.EAST);
        conteudo.add(operacoes, BorderLayout.CENTER);
        frame.setContentPane(conteudo);
    }

    @Override
    public void configControls(JFrame frame) {
        indicadores.atualizar();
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
        frame.setSize(Math.max(width, frame.getMinimumSize().width), Math.max(height, tamanho.height));
        return frame;
    }
}
