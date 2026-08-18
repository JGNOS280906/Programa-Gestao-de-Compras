package src.ui;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class CalendarioVisual extends JDialog {
    private String dataSelecionada = "";
    private JLabel lblMesAno;
    private JPanel painelDias;
    private Calendar calendarioAtual;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public CalendarioVisual(Window parent, String dataInicial) {
        super(parent, "Selecionar Data", ModalityType.APPLICATION_MODAL);
        setSize(400, 260);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        calendarioAtual = Calendar.getInstance();
        try {
            if (dataInicial != null && !dataInicial.isEmpty()) {
                calendarioAtual.setTime(sdf.parse(dataInicial));
            }
        } catch (Exception e) {
        }

        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));

        JButton btnAnoAnt = new JButton("<<");
        JButton btnMesAnt = new JButton("<");

        lblMesAno = new JLabel("", SwingConstants.CENTER);
        lblMesAno.setPreferredSize(new Dimension(110, 20));
        lblMesAno.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton btnMesProx = new JButton(">");
        JButton btnAnoProx = new JButton(">>");

        btnAnoAnt.addActionListener(e -> {
            calendarioAtual.add(Calendar.YEAR, -1);
            atualizarCalendario();
        });

        btnMesAnt.addActionListener(e -> {
            calendarioAtual.add(Calendar.MONTH, -1);
            atualizarCalendario();
        });

        btnMesProx.addActionListener(e -> {
            calendarioAtual.add(Calendar.MONTH, 1);
            atualizarCalendario();
        });

        btnAnoProx.addActionListener(e -> {
            calendarioAtual.add(Calendar.YEAR, 1);
            atualizarCalendario();
        });

        painelTopo.add(btnAnoAnt);
        painelTopo.add(btnMesAnt);
        painelTopo.add(lblMesAno);
        painelTopo.add(btnMesProx);
        painelTopo.add(btnAnoProx);

        add(painelTopo, BorderLayout.NORTH);

        painelDias = new JPanel(new GridLayout(0, 7, 2, 2));
        add(painelDias, BorderLayout.CENTER);

        atualizarCalendario();
    }

    private void atualizarCalendario() {
        painelDias.removeAll();
        String[] diasSemana = {"Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb"};

        for (String ds : diasSemana) {
            painelDias.add(new JLabel(ds, SwingConstants.CENTER));
        }

        Calendar temp = (Calendar) calendarioAtual.clone();
        temp.set(Calendar.DAY_OF_MONTH, 1);
        int primeiroDiaSemana = temp.get(Calendar.DAY_OF_WEEK);
        int diasNoMes = temp.getActualMaximum(Calendar.DAY_OF_MONTH);

        lblMesAno.setText(String.format("%02d / %d", (temp.get(Calendar.MONTH) + 1), temp.get(Calendar.YEAR)));

        for (int i = 1; i < primeiroDiaSemana; i++) {
            painelDias.add(new JLabel(""));
        }

        for (int i = 1; i <= diasNoMes; i++) {
            final int dia = i;
            JButton btnDia = new JButton(String.valueOf(i));
            btnDia.setMargin(new Insets(2, 2, 2, 2));

            btnDia.addActionListener(e -> {
                Calendar c = (Calendar) calendarioAtual.clone();
                c.set(Calendar.DAY_OF_MONTH, dia);
                dataSelecionada = sdf.format(c.getTime());
                dispose();
            });

            painelDias.add(btnDia);
        }

        painelDias.revalidate();
        painelDias.repaint();
    }

    public String exibir() {
        setVisible(true);
        return dataSelecionada;
    }
}


