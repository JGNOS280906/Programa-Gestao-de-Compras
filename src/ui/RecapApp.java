package src.ui;

import src.exceptions.DataInvalidaException;
import src.exceptions.PersistenciaException;
import src.models.Compra;
import src.models.Fornecedor;
import src.models.Produto;
import src.services.CaminhoDados;
import src.services.FiltroCompras;
import src.services.RepositorioDados;
import src.services.ValorMonetarioParser;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
public class RecapApp extends JFrame {
    private List<Produto> produtos = new ArrayList<>();
    private List<Fornecedor> fornecedores = new ArrayList<>();
    private List<Compra> compras = new ArrayList<>();
    private final CaminhoDados caminhoDados = new CaminhoDados();
    private final RepositorioDados repositorioDados = new RepositorioDados();
    private final FiltroCompras filtroCompras = new FiltroCompras();
    private final ValorMonetarioParser valorMonetarioParser = new ValorMonetarioParser();

    private final String ARQ_PROD;
    private final String ARQ_FORN;
    private final String ARQ_COMP;

    private DefaultTableModel modeloProdutos, modeloFornecedores, modeloCompras;

    private JComboBox<Produto> cbProdutosFiltro;
    private JComboBox<Fornecedor> cbFornecedoresFiltro;
    private JComboBox<Produto> cbProdutosBI;

    private JTextField txtDataInicioFiltro;
    private JTextField txtDataFimFiltro;

    private JLabel lblResumoRegistros;
    private JLabel lblResumoQtdTotal;
    private JLabel lblResumoValorTotal;
    private JTable tabelaCompras;

    private final Locale LOCAL_BR = new Locale("pt", "BR");

    private float lerValorMonetario(String texto) throws NumberFormatException {
        return valorMonetarioParser.converter(texto);
    }

    public RecapApp() {
        super("Recap - Gestão de Suprimentos (Cloud Sync)");

        String pastaBase = obterCaminhoOneDrive();
        ARQ_PROD = pastaBase + "produtos.dat";
        ARQ_FORN = pastaBase + "fornecedores.dat";
        ARQ_COMP = pastaBase + "compras.dat";

        carregarDados();
        configurarInterface();
    }

    private String obterCaminhoOneDrive() {
        return caminhoDados.obterPastaBase();
    }

    private void configurarInterface() {
        setSize(1150, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Compras", criarPainelCompras());
        abas.addTab("Produtos", criarPainelProdutos());
        abas.addTab("Fornecedores", criarPainelFornecedores());
        abas.addTab("Relatórios BI", criarPainelBI());

        add(abas);
    }

    private JPanel criarPainelProdutos() {
        JPanel painel = new JPanel(new BorderLayout());

        modeloProdutos = new DefaultTableModel(new String[]{"ID", "Nome do Produto"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }

            @Override
            public void setValueAt(Object aValue, int row, int column) {
                String novoNome = aValue.toString().trim();
                if (novoNome.isEmpty()) {
                    JOptionPane.showMessageDialog(RecapApp.this, "O nome do produto não pode ficar em branco.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int id = (int) getValueAt(row, 0);
                Produto p = produtos.stream().filter(prod -> prod.getId() == id).findFirst().orElse(null);

                if (p != null) {
                    p.setNome(novoNome);

                    for (Compra c : compras) {
                        if (c.getProduto().getId() == p.getId()) {
                            c.getProduto().setNome(novoNome);
                        }
                    }

                    salvarDados(produtos, ARQ_PROD);
                    salvarDados(compras, ARQ_COMP);
                    super.setValueAt(novoNome, row, column);
                    atualizarComboBoxesGlobais();
                }
            }
        };

        JTable tabela = new JTable(modeloProdutos);
        atualizarTabelaProdutos();

        JPanel painelTopo = new JPanel();
        JTextField txtNome = new JTextField(20);
        JButton btnAdicionar = new JButton("Cadastrar");
        JButton btnEditar = new JButton("Editar Selecionado");
        JButton btnExcluir = new JButton("Excluir Selecionado");

        btnExcluir.setBackground(new Color(231, 76, 60));
        btnExcluir.setForeground(Color.WHITE);
        btnEditar.setBackground(new Color(241, 196, 15));

        btnAdicionar.addActionListener(e -> {
            String nome = txtNome.getText().trim();
            if (!nome.isEmpty()) {
                int novoId = produtos.isEmpty() ? 1 : produtos.get(produtos.size() - 1).getId() + 1;
                produtos.add(new Produto(novoId, nome));
                salvarDados(produtos, ARQ_PROD);
                atualizarTabelaProdutos();
                atualizarComboBoxesGlobais();
                txtNome.setText("");
            }
        });

        btnEditar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um produto na tabela primeiro.");
                return;
            }

            int id = (int) modeloProdutos.getValueAt(linha, 0);
            Produto p = produtos.stream().filter(prod -> prod.getId() == id).findFirst().orElse(null);

            if (p != null) {
                String novoNome = JOptionPane.showInputDialog(this, "Editar nome do Produto:", p.getNome());
                if (novoNome != null && !novoNome.trim().isEmpty()) {
                    tabela.setValueAt(novoNome.trim(), linha, 1);
                }
            }
        });

        btnExcluir.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um produto na tabela primeiro.");
                return;
            }

            int idProd = (int) modeloProdutos.getValueAt(linha, 0);

            boolean emUso = compras.stream().anyMatch(c -> c.getProduto().getId() == idProd);
            if (emUso) {
                JOptionPane.showMessageDialog(this, "ERRO: Este produto não pode ser apagado porque já possui compras registradas no histórico.");
                return;
            }

            if (JOptionPane.showConfirmDialog(this, "Tem certeza que deseja apagar este produto?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                produtos.removeIf(p -> p.getId() == idProd);
                salvarDados(produtos, ARQ_PROD);
                atualizarTabelaProdutos();
                atualizarComboBoxesGlobais();
            }
        });

        painelTopo.add(new JLabel("Nome do Produto:"));
        painelTopo.add(txtNome);
        painelTopo.add(btnAdicionar);
        painelTopo.add(btnEditar);
        painelTopo.add(btnExcluir);

        painel.add(painelTopo, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarPainelFornecedores() {
        JPanel painel = new JPanel(new BorderLayout());

        modeloFornecedores = new DefaultTableModel(new String[]{"ID", "Empresa Fornecedora"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }

            @Override
            public void setValueAt(Object aValue, int row, int column) {
                String novoNome = aValue.toString().trim();
                if (novoNome.isEmpty()) {
                    JOptionPane.showMessageDialog(RecapApp.this, "O nome do fornecedor não pode ficar em branco.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int id = (int) getValueAt(row, 0);
                Fornecedor f = fornecedores.stream().filter(forn -> forn.getId() == id).findFirst().orElse(null);

                if (f != null) {
                    f.setNome(novoNome);

                    for (Compra c : compras) {
                        if (c.getFornecedor().getId() == f.getId()) {
                            c.getFornecedor().setNome(novoNome);
                        }
                    }

                    salvarDados(fornecedores, ARQ_FORN);
                    salvarDados(compras, ARQ_COMP);
                    super.setValueAt(novoNome, row, column);
                    atualizarComboBoxesGlobais();
                }
            }
        };

        JTable tabela = new JTable(modeloFornecedores);
        atualizarTabelaFornecedores();

        JPanel painelTopo = new JPanel();
        JTextField txtNome = new JTextField(20);
        JButton btnAdicionar = new JButton("Cadastrar");
        JButton btnEditar = new JButton("Editar Selecionado");
        JButton btnExcluir = new JButton("Excluir Selecionado");

        btnExcluir.setBackground(new Color(231, 76, 60));
        btnExcluir.setForeground(Color.WHITE);
        btnEditar.setBackground(new Color(241, 196, 15));

        btnAdicionar.addActionListener(e -> {
            String nome = txtNome.getText().trim();
            if (!nome.isEmpty()) {
                int novoId = fornecedores.isEmpty() ? 1 : fornecedores.get(fornecedores.size() - 1).getId() + 1;
                fornecedores.add(new Fornecedor(novoId, nome));
                salvarDados(fornecedores, ARQ_FORN);
                atualizarTabelaFornecedores();
                atualizarComboBoxesGlobais();
                txtNome.setText("");
            }
        });

        btnEditar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um fornecedor na tabela primeiro.");
                return;
            }

            int id = (int) modeloFornecedores.getValueAt(linha, 0);
            Fornecedor f = fornecedores.stream().filter(forn -> forn.getId() == id).findFirst().orElse(null);

            if (f != null) {
                String novoNome = JOptionPane.showInputDialog(this, "Editar nome da Empresa Fornecedora:", f.getNome());
                if (novoNome != null && !novoNome.trim().isEmpty()) {
                    tabela.setValueAt(novoNome.trim(), linha, 1);
                }
            }
        });

        btnExcluir.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um fornecedor na tabela primeiro.");
                return;
            }

            int idForn = (int) modeloFornecedores.getValueAt(linha, 0);

            boolean emUso = compras.stream().anyMatch(c -> c.getFornecedor().getId() == idForn);
            if (emUso) {
                JOptionPane.showMessageDialog(this, "ERRO: Este fornecedor não pode ser apagado porque já possui compras registradas no histórico.");
                return;
            }

            if (JOptionPane.showConfirmDialog(this, "Tem certeza que deseja apagar este fornecedor?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                fornecedores.removeIf(f -> f.getId() == idForn);
                salvarDados(fornecedores, ARQ_FORN);
                atualizarTabelaFornecedores();
                atualizarComboBoxesGlobais();
            }
        });

        painelTopo.add(new JLabel("Nome do Fornecedor:"));
        painelTopo.add(txtNome);
        painelTopo.add(btnAdicionar);
        painelTopo.add(btnEditar);
        painelTopo.add(btnExcluir);

        painel.add(painelTopo, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarPainelCompras() {
        JPanel painelPrincipal = new JPanel(new BorderLayout());
        JPanel painelNorte = new JPanel(new BorderLayout());

        JPanel painelAcoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelAcoes.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnNovaCompra = new JButton("+ REGISTRAR NOVA COMPRA");
        btnNovaCompra.setBackground(new Color(46, 204, 113));
        btnNovaCompra.setForeground(Color.WHITE);
        btnNovaCompra.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnNovaCompra.setPreferredSize(new Dimension(250, 40));

        btnNovaCompra.addActionListener(e -> {
            if (produtos.isEmpty() || fornecedores.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Você precisa cadastrar pelo menos 1 Produto e 1 Fornecedor antes de registrar uma compra!", "Aviso do Sistema", JOptionPane.WARNING_MESSAGE);
            } else {
                abrirJanelaCompra(null);
            }
        });

        painelAcoes.add(btnNovaCompra);

        JPanel painelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        painelFiltro.setBorder(BorderFactory.createTitledBorder("Pesquisar / Filtrar Histórico"));

        txtDataInicioFiltro = new JTextField(8);
        JButton btnCalInicioFiltro = new JButton("📅");
        JPanel pnlDataInFiltro = new JPanel(new BorderLayout(5, 0));
        pnlDataInFiltro.add(txtDataInicioFiltro, BorderLayout.CENTER);
        pnlDataInFiltro.add(btnCalInicioFiltro, BorderLayout.EAST);

        txtDataFimFiltro = new JTextField(8);
        JButton btnCalFimFiltro = new JButton("📅");
        JPanel pnlDataFimFiltro = new JPanel(new BorderLayout(5, 0));
        pnlDataFimFiltro.add(txtDataFimFiltro, BorderLayout.CENTER);
        pnlDataFimFiltro.add(btnCalFimFiltro, BorderLayout.EAST);

        cbProdutosFiltro = new JComboBox<>();
        cbFornecedoresFiltro = new JComboBox<>();

        JButton btnFiltrar = new JButton("Filtrar Tabela");
        JButton btnLimpar = new JButton("Limpar Filtros");

        painelFiltro.add(new JLabel("Data Inicial:"));
        painelFiltro.add(pnlDataInFiltro);
        painelFiltro.add(new JLabel("Data Final:"));
        painelFiltro.add(pnlDataFimFiltro);
        painelFiltro.add(new JLabel("Produto:"));
        painelFiltro.add(cbProdutosFiltro);
        painelFiltro.add(new JLabel("Fornecedor:"));
        painelFiltro.add(cbFornecedoresFiltro);
        painelFiltro.add(btnFiltrar);
        painelFiltro.add(btnLimpar);

        btnCalInicioFiltro.addActionListener(e -> {
            CalendarioVisual cal = new CalendarioVisual(this, txtDataInicioFiltro.getText());
            String dataSel = cal.exibir();
            if (!dataSel.isEmpty()) {
                txtDataInicioFiltro.setText(dataSel);
            }
        });

        btnCalFimFiltro.addActionListener(e -> {
            CalendarioVisual cal = new CalendarioVisual(this, txtDataFimFiltro.getText());
            String dataSel = cal.exibir();
            if (!dataSel.isEmpty()) {
                txtDataFimFiltro.setText(dataSel);
            }
        });

        btnFiltrar.addActionListener(e -> aplicarFiltrosCompras());

        btnLimpar.addActionListener(e -> {
            txtDataInicioFiltro.setText("");
            txtDataFimFiltro.setText("");
            if (cbProdutosFiltro.getItemCount() > 0) cbProdutosFiltro.setSelectedIndex(0);
            if (cbFornecedoresFiltro.getItemCount() > 0) cbFornecedoresFiltro.setSelectedIndex(0);
            aplicarFiltrosCompras();
        });

        painelNorte.add(painelAcoes, BorderLayout.NORTH);
        painelNorte.add(painelFiltro, BorderLayout.CENTER);

        modeloCompras = new DefaultTableModel(new String[]{"ID", "Data", "Produto", "Fornecedor", "Qtd", "Valor Total (R$)", "Descrição"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1 || column == 4 || column == 5 || column == 6;
            }

            @Override
            public void setValueAt(Object aValue, int row, int column) {
                int idCompra = (int) getValueAt(row, 0);
                Compra c = compras.stream().filter(comp -> comp.getIdCompra() == idCompra).findFirst().orElse(null);
                if (c == null) return;

                String strVal = aValue.toString().trim();

                if (column == 1) {
                    SimpleDateFormat validadorData = new SimpleDateFormat("dd/MM/yyyy");
                    validadorData.setLenient(false);
                    try {
                        validadorData.parse(strVal);
                        c.setData(strVal);
                        super.setValueAt(strVal, row, column);
                    } catch (ParseException ex) {
                        JOptionPane.showMessageDialog(RecapApp.this, "Data inválida capturada inline! Use o padrão dd/MM/aaaa.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else if (column == 4) {
                    try {
                        int qtd = Integer.parseInt(strVal);
                        if (qtd <= 0) {
                            JOptionPane.showMessageDialog(RecapApp.this, "A quantidade informada precisa ser maior que zero.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        c.setQuantidade(qtd);
                        super.setValueAt(qtd, row, column);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(RecapApp.this, "Quantidade inválida. Digite um número inteiro.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else if (column == 5) {
                    try {
                        float valor = lerValorMonetario(strVal);
                        if (valor < 0) {
                            JOptionPane.showMessageDialog(RecapApp.this, "O valor total da compra não pode ser negativo.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        c.setValorCompra(valor);
                        super.setValueAt(String.format(LOCAL_BR, "%,.2f", valor), row, column);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(RecapApp.this, "Formato monetário de valor total inválido.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else if (column == 6) {
                    c.setDescricao(strVal);
                    super.setValueAt(strVal, row, column);
                }

                salvarDados(compras, ARQ_COMP);
                recalcularTotaisRodape();
            }
        };

        tabelaCompras = new JTable(modeloCompras);
        tabelaCompras.getColumnModel().getColumn(6).setPreferredWidth(200);
        tabelaCompras.setRowHeight(25);

        JPanel painelRodape = new JPanel(new BorderLayout());
        painelRodape.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        JPanel pnlEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnEditarCompra = new JButton("Editar Compra Selecionada");
        JButton btnExcluirCompra = new JButton("Excluir Compra Selecionada");

        btnEditarCompra.setBackground(new Color(241, 196, 15));
        btnExcluirCompra.setBackground(new Color(231, 76, 60));
        btnExcluirCompra.setForeground(Color.WHITE);

        btnEditarCompra.addActionListener(e -> {
            int linha = tabelaCompras.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione uma compra na tabela para editar.");
                return;
            }

            int id = (int) modeloCompras.getValueAt(linha, 0);
            Compra c = compras.stream().filter(comp -> comp.getIdCompra() == id).findFirst().orElse(null);

            if (c != null) {
                abrirJanelaCompra(c);
            }
        });

        btnExcluirCompra.addActionListener(e -> {
            int linha = tabelaCompras.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione uma compra na tabela para excluir.");
                return;
            }

            int idCompra = (int) modeloCompras.getValueAt(linha, 0);

            if (JOptionPane.showConfirmDialog(this, "Atenção: Tem certeza que deseja apagar o registro desta compra permanentemente?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                compras.removeIf(c -> c.getIdCompra() == idCompra);
                salvarDados(compras, ARQ_COMP);
                aplicarFiltrosCompras();
            }
        });

        pnlEsquerda.add(btnEditarCompra);
        pnlEsquerda.add(btnExcluirCompra);

        JPanel pnlDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        lblResumoRegistros = new JLabel("Registros: 0");
        lblResumoQtdTotal = new JLabel("Itens Físicos: 0");
        lblResumoValorTotal = new JLabel("Total Financeiro: R$ 0,00");

        Font fonteResumo = new Font("SansSerif", Font.BOLD, 14);
        lblResumoRegistros.setFont(fonteResumo);
        lblResumoQtdTotal.setFont(fonteResumo);
        lblResumoValorTotal.setFont(fonteResumo);
        lblResumoValorTotal.setForeground(new Color(0, 102, 0));

        pnlDireita.add(lblResumoRegistros);
        pnlDireita.add(lblResumoQtdTotal);
        pnlDireita.add(lblResumoValorTotal);

        painelRodape.add(pnlEsquerda, BorderLayout.WEST);
        painelRodape.add(pnlDireita, BorderLayout.EAST);

        painelPrincipal.add(painelNorte, BorderLayout.NORTH);
        painelPrincipal.add(new JScrollPane(tabelaCompras), BorderLayout.CENTER);
        painelPrincipal.add(painelRodape, BorderLayout.SOUTH);

        return painelPrincipal;
    }

    private void abrirJanelaCompra(Compra compraEditada) {
        String tituloJanela = (compraEditada == null) ? "Registrar Nova Compra" : "Editar Registro de Compra";
        JDialog janela = new JDialog(this, tituloJanela, true);
        janela.setSize(500, 500);
        janela.setLocationRelativeTo(this);
        janela.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 20));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JComboBox<Produto> cbProd = new JComboBox<>();
        JComboBox<Fornecedor> cbForn = new JComboBox<>();

        for (Produto p : produtos) {
            cbProd.addItem(p);
        }
        for (Fornecedor f : fornecedores) {
            cbForn.addItem(f);
        }

        JTextField txtQtd = new JTextField();
        JTextField txtValor = new JTextField();
        JTextField txtDescricao = new JTextField();

        txtValor.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                String val = txtValor.getText().trim();
                if (!val.isEmpty()) {
                    try {
                        float num = lerValorMonetario(val);
                        txtValor.setText(String.format(LOCAL_BR, "%,.2f", num));
                    } catch (Exception ex) {
                    }
                }
            }
        });

        JPanel pnlData = new JPanel(new BorderLayout(5, 0));
        JTextField txtData = new JTextField(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        JButton btnCalendario = new JButton("...");

        btnCalendario.addActionListener(e -> {
            CalendarioVisual cal = new CalendarioVisual(janela, txtData.getText());
            String dataSel = cal.exibir();
            if (!dataSel.isEmpty()) {
                txtData.setText(dataSel);
            }
        });

        pnlData.add(txtData, BorderLayout.CENTER);
        pnlData.add(btnCalendario, BorderLayout.EAST);

        if (compraEditada != null) {
            for (int i = 0; i < cbProd.getItemCount(); i++) {
                if (cbProd.getItemAt(i).getId() == compraEditada.getProduto().getId()) {
                    cbProd.setSelectedIndex(i);
                }
            }
            for (int i = 0; i < cbForn.getItemCount(); i++) {
                if (cbForn.getItemAt(i).getId() == compraEditada.getFornecedor().getId()) {
                    cbForn.setSelectedIndex(i);
                }
            }

            txtQtd.setText(String.valueOf(compraEditada.getQuantidade()));
            txtValor.setText(String.format(LOCAL_BR, "%,.2f", compraEditada.getValorCompra()));
            txtData.setText(compraEditada.getData());

            if (compraEditada.getDescricao() != null) {
                txtDescricao.setText(compraEditada.getDescricao());
            }
        }

        form.add(new JLabel("Produto Selecionado:"));
        form.add(cbProd);
        form.add(new JLabel("Fornecedor:"));
        form.add(cbForn);
        form.add(new JLabel("Quantidade:"));
        form.add(txtQtd);
        form.add(new JLabel("Valor Total Gasto (R$):"));
        form.add(txtValor);
        form.add(new JLabel("Data da Compra:"));
        form.add(pnlData);
        form.add(new JLabel("Descrição / Observação:"));
        form.add(txtDescricao);

        JPanel pnlBotao = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBotao.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JButton btnSalvar = new JButton("Salvar Registro no Banco de Dados");
        btnSalvar.setBackground(new Color(46, 204, 113));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnSalvar.setPreferredSize(new Dimension(300, 40));

        btnSalvar.addActionListener(e -> {
            try {
                Produto prod = (Produto) cbProd.getSelectedItem();
                Fornecedor forn = (Fornecedor) cbForn.getSelectedItem();
                int qtd = Integer.parseInt(txtQtd.getText());

                float valor = lerValorMonetario(txtValor.getText());
                String data = txtData.getText().trim();
                String desc = txtDescricao.getText().trim();

                if (prod == null || forn == null) {
                    JOptionPane.showMessageDialog(janela, "Selecione Produto e Fornecedor!");
                    return;
                }

                if (qtd <= 0) {
                    JOptionPane.showMessageDialog(janela, "A quantidade informada precisa ser maior que zero.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (valor < 0) {
                    JOptionPane.showMessageDialog(janela, "O valor total da compra não pode ser negativo.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                SimpleDateFormat validadorData = new SimpleDateFormat("dd/MM/yyyy");
                validadorData.setLenient(false);
                try {
                    validadorData.parse(data);
                } catch (ParseException ex) {
                    JOptionPane.showMessageDialog(janela, "Data inválida! Por favor, utilize o botão do calendário ou digite no formato correto: dd/MM/aaaa", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (compraEditada == null) {
                    int novoId = compras.isEmpty() ? 1 : compras.get(compras.size() - 1).getIdCompra() + 1;
                    compras.add(new Compra(novoId, prod, forn, qtd, valor, data, desc));
                    JOptionPane.showMessageDialog(this, "Nova compra registrada com sucesso!");
                } else {
                    compraEditada.setProduto(prod);
                    compraEditada.setFornecedor(forn);
                    compraEditada.setQuantidade(qtd);
                    compraEditada.setValorCompra(valor);
                    compraEditada.setData(data);
                    compraEditada.setDescricao(desc);
                    JOptionPane.showMessageDialog(this, "Registro de compra atualizado com sucesso!");
                }

                salvarDados(compras, ARQ_COMP);
                aplicarFiltrosCompras();
                janela.dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(janela, "Erro: Verifique se digitou a Quantidade e o Valor numérico corretamente.");
            }
        });

        pnlBotao.add(btnSalvar);

        janela.add(form, BorderLayout.CENTER);
        janela.add(pnlBotao, BorderLayout.SOUTH);
        janela.setVisible(true);
    }

    private JPanel criarPainelBI() {
        JPanel painel = new JPanel(new BorderLayout());

        JTextArea txtRelatorio = new JTextArea();
        txtRelatorio.setEditable(false);
        txtRelatorio.setFont(new Font("Consolas", Font.PLAIN, 14));
        txtRelatorio.setBackground(new Color(30, 30, 30));
        txtRelatorio.setForeground(new Color(0, 255, 0));
        txtRelatorio.setMargin(new Insets(15, 15, 15, 15));

        JPanel painelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        painelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros de Análise de BI"));

        JTextField txtDataInicioBI = new JTextField(8);
        JButton btnCalInicioBI = new JButton("📅");
        JPanel pnlDataInBI = new JPanel(new BorderLayout(5, 0));
        pnlDataInBI.add(txtDataInicioBI, BorderLayout.CENTER);
        pnlDataInBI.add(btnCalInicioBI, BorderLayout.EAST);

        JTextField txtDataFimBI = new JTextField(8);
        JButton btnCalFimBI = new JButton("📅");
        JPanel pnlDataFimBI = new JPanel(new BorderLayout(5, 0));
        pnlDataFimBI.add(txtDataFimBI, BorderLayout.CENTER);
        pnlDataFimBI.add(btnCalFimBI, BorderLayout.EAST);

        cbProdutosBI = new JComboBox<>();

        painelFiltros.add(new JLabel("Data Inicial:"));
        painelFiltros.add(pnlDataInBI);
        painelFiltros.add(new JLabel("Data Final:"));
        painelFiltros.add(pnlDataFimBI);
        painelFiltros.add(new JLabel("Produto Específico:"));
        painelFiltros.add(cbProdutosBI);

        btnCalInicioBI.addActionListener(e -> {
            CalendarioVisual cal = new CalendarioVisual(this, txtDataInicioBI.getText());
            String dataSel = cal.exibir();
            if (!dataSel.isEmpty()) {
                txtDataInicioBI.setText(dataSel);
            }
        });

        btnCalFimBI.addActionListener(e -> {
            CalendarioVisual cal = new CalendarioVisual(this, txtDataFimBI.getText());
            String dataSel = cal.exibir();
            if (!dataSel.isEmpty()) {
                txtDataFimBI.setText(dataSel);
            }
        });

        JPanel painelBotoes = new JPanel(new GridLayout(6, 1, 10, 10));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton btnCurvaABC = new JButton("1. Curva ABC (Fornecedores)");
        JButton btnRanking = new JButton("2. Ranking de Saídas (Volume)");
        JButton btnGastosMensais = new JButton("3. Resumo de Caixa Mensal");
        JButton btnEvolucaoPreco = new JButton("4. Histórico e Inflação de Preço");
        JButton btnTicketMedio = new JButton("5. Visão Geral da Operação");

        painelBotoes.add(btnCurvaABC);
        painelBotoes.add(btnRanking);
        painelBotoes.add(btnGastosMensais);
        painelBotoes.add(btnEvolucaoPreco);
        painelBotoes.add(btnTicketMedio);

        btnCurvaABC.addActionListener(e -> {
            List<Compra> filtradas = motorFiltrarDatas(compras, txtDataInicioBI.getText(), txtDataFimBI.getText());
            if (filtradas == null) return;

            StringBuilder sb = new StringBuilder();
            sb.append("=== CURVA ABC DE FORNECEDORES ===\n\n");

            float gastoTotal = 0;
            Map<String, Float> map = new HashMap<>();

            for (Compra c : filtradas) {
                gastoTotal += c.getValorCompra();
                map.put(c.getFornecedor().getNome(), map.getOrDefault(c.getFornecedor().getNome(), 0f) + c.getValorCompra());
            }

            sb.append(String.format(LOCAL_BR, "INVESTIMENTO TOTAL NO PERÍODO: R$ %,.2f\n\n", gastoTotal));

            List<Map.Entry<String, Float>> lista = new ArrayList<>(map.entrySet());
            lista.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            for (Map.Entry<String, Float> entry : lista) {
                float porcentagem = (gastoTotal > 0) ? (entry.getValue() / gastoTotal) * 100 : 0;
                sb.append(String.format(LOCAL_BR, "Empresa: %-25s | Valor Pago: R$ %,.2f | Fatias: %5.2f%%\n", entry.getKey(), entry.getValue(), porcentagem));
            }

            txtRelatorio.setText(sb.toString());
        });

        btnRanking.addActionListener(e -> {
            List<Compra> filtradas = motorFiltrarDatas(compras, txtDataInicioBI.getText(), txtDataFimBI.getText());
            if (filtradas == null) return;

            StringBuilder sb = new StringBuilder();
            sb.append("=== RANKING DE PRODUTOS MAIS COMPRADOS (GIRO) ===\n\n");

            Map<String, Integer> map = new HashMap<>();

            for (Compra c : filtradas) {
                map.put(c.getProduto().getNome(), map.getOrDefault(c.getProduto().getNome(), 0) + c.getQuantidade());
            }

            List<Map.Entry<String, Integer>> lista = new ArrayList<>(map.entrySet());
            lista.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            int p = 1;
            for (Map.Entry<String, Integer> entry : lista) {
                sb.append(String.format("%02dº Lugar -> Produto: %-30s | Volume Comprado: %d unidades\n", p++, entry.getKey(), entry.getValue()));
            }

            txtRelatorio.setText(sb.toString());
        });

        btnGastosMensais.addActionListener(e -> {
            List<Compra> filtradas = motorFiltrarDatas(compras, txtDataInicioBI.getText(), txtDataFimBI.getText());
            if (filtradas == null) return;

            StringBuilder sb = new StringBuilder();
            sb.append("=== FLUXO DE CAIXA DE SUPRIMENTOS MENSAL ===\n\n");

            Map<String, Float> map = new HashMap<>();

            for (Compra c : filtradas) {
                String mesAno = c.getData().length() >= 10 ? c.getData().substring(3, 10) : c.getData();
                map.put(mesAno, map.getOrDefault(mesAno, 0f) + c.getValorCompra());
            }

            List<Map.Entry<String, Float>> lista = new ArrayList<>(map.entrySet());
            lista.sort(Map.Entry.comparingByKey());

            for (Map.Entry<String, Float> entry : lista) {
                sb.append(String.format(LOCAL_BR, "Competência (Mês/Ano): %-10s | Saída de Caixa: R$ %,.2f\n", entry.getKey(), entry.getValue()));
            }

            txtRelatorio.setText(sb.toString());
        });

        btnEvolucaoPreco.addActionListener(e -> {
            Produto p = (Produto) cbProdutosBI.getSelectedItem();
            if (p == null || p.getId() == -1) {
                JOptionPane.showMessageDialog(this, "Por favor, selecione um produto específico no filtro superior.");
                return;
            }

            List<Compra> filtradas = motorFiltrarDatas(compras, txtDataInicioBI.getText(), txtDataFimBI.getText());
            if (filtradas == null) return;

            StringBuilder sb = new StringBuilder();
            sb.append("=== HISTÓRICO DE VARIAÇÃO DE PREÇO (INFLAÇÃO) ===\n");
            sb.append("Produto Analisado: ").append(p.getNome().toUpperCase()).append("\n\n");

            float precoAnterior = -1;
            boolean encontrou = false;

            for (Compra c : filtradas) {
                if (c.getProduto().getId() == p.getId()) {
                    encontrou = true;
                    float precoUnitario = c.getValorCompra() / c.getQuantidade();

                    String tendencia = "";
                    if (precoAnterior != -1) {
                        if (precoUnitario > precoAnterior) tendencia = "(↑ AUMENTOU)";
                        else if (precoUnitario < precoAnterior) tendencia = "(↓ CAIU)";
                        else tendencia = "(= ESTÁVEL)";
                    }

                    sb.append(String.format(LOCAL_BR, "Data: %s | Qtd: %-4d | Fornecedor: %-15s | Preço Unitário: R$ %,.2f %s\n", c.getData(), c.getQuantidade(), c.getFornecedor().getNome(), precoUnitario, tendencia));

                    precoAnterior = precoUnitario;
                }
            }

            if (!encontrou) {
                sb.append("Nenhuma compra deste produto foi encontrada no período filtrado.");
            }

            txtRelatorio.setText(sb.toString());
        });

        btnTicketMedio.addActionListener(e -> {
            List<Compra> filtradas = motorFiltrarDatas(compras, txtDataInicioBI.getText(), txtDataFimBI.getText());
            if (filtradas == null) return;

            int transacoes = filtradas.size();
            float gastoTotal = 0;
            int volumeItens = 0;

            for (Compra c : filtradas) {
                gastoTotal += c.getValorCompra();
                volumeItens += c.getQuantidade();
            }

            float ticketMedio = (transacoes > 0) ? (gastoTotal / transacoes) : 0;

            StringBuilder sb = new StringBuilder();
            sb.append("=== VISÃO GERAL DE OPERAÇÕES DE COMPRA ===\n\n");
            sb.append(String.format("Total de Pedidos/Transações processadas: %d\n", transacoes));
            sb.append(String.format("Volume Total de Itens Físicos Adquiridos: %d unidades\n", volumeItens));
            sb.append(String.format(LOCAL_BR, "Gasto Financeiro Acumulado: R$ %,.2f\n\n", gastoTotal));
            sb.append(String.format(LOCAL_BR, "=> TICKET MÉDIO POR COMPRA: R$ %,.2f\n", ticketMedio));

            txtRelatorio.setText(sb.toString());
        });

        painel.add(painelFiltros, BorderLayout.NORTH);
        painel.add(painelBotoes, BorderLayout.WEST);
        painel.add(new JScrollPane(txtRelatorio), BorderLayout.CENTER);

        atualizarComboBoxesGlobais();

        return painel;
    }


    private List<Compra> motorFiltrarDatas(List<Compra> listaOrig, String sIn, String sFim) {
        try {
            return filtroCompras.filtrarPorPeriodo(listaOrig, sIn, sFim);
        } catch (DataInvalidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return null;
        }
    }

    private void aplicarFiltrosCompras() {
        if (tabelaCompras == null) return;

        List<Compra> listaFilt = motorFiltrarDatas(compras, txtDataInicioFiltro.getText(), txtDataFimFiltro.getText());
        if (listaFilt == null) return;

        Produto pFiltro = (Produto) cbProdutosFiltro.getSelectedItem();
        Fornecedor fFiltro = (Fornecedor) cbFornecedoresFiltro.getSelectedItem();

        modeloCompras.setRowCount(0);

        for (Compra c : listaFilt) {
            boolean pP = (pFiltro == null || pFiltro.getId() == -1 || c.getProduto().getId() == pFiltro.getId());
            boolean pF = (fFiltro == null || fFiltro.getId() == -1 || c.getFornecedor().getId() == fFiltro.getId());

            if (pP && pF) {
                String descricaoLimpa = (c.getDescricao() != null) ? c.getDescricao() : "";

                modeloCompras.addRow(new Object[]{
                        c.getIdCompra(),
                        c.getData(),
                        c.getProduto().getNome(),
                        c.getFornecedor().getNome(),
                        c.getQuantidade(),
                        String.format(LOCAL_BR, "%,.2f", c.getValorCompra()),
                        descricaoLimpa
                });
            }
        }

        recalcularTotaisRodape();
    }

    private void recalcularTotaisRodape() {
        int qtdR = modeloCompras.getRowCount();
        int qtdI = 0;
        float valorT = 0;

        for (int i = 0; i < qtdR; i++) {
            try {
                int qtd = Integer.parseInt(modeloCompras.getValueAt(i, 4).toString());

                float valor = lerValorMonetario(modeloCompras.getValueAt(i, 5).toString());

                qtdI += qtd;
                valorT += valor;
            } catch (Exception e) {
            }
        }

        lblResumoRegistros.setText("Registros: " + qtdR);
        lblResumoQtdTotal.setText("Itens Físicos: " + qtdI);
        lblResumoValorTotal.setText(String.format(LOCAL_BR, "Total Financeiro: R$ %,.2f", valorT));
    }

    private void atualizarTabelaProdutos() {
        modeloProdutos.setRowCount(0);
        for (Produto p : produtos) {
            modeloProdutos.addRow(new Object[]{p.getId(), p.getNome()});
        }
    }

    private void atualizarTabelaFornecedores() {
        modeloFornecedores.setRowCount(0);
        for (Fornecedor f : fornecedores) {
            modeloFornecedores.addRow(new Object[]{f.getId(), f.getNome()});
        }
    }

    private void atualizarComboBoxesGlobais() {
        Produto tP = new Produto(-1, "--- TODOS ---");
        Fornecedor tF = new Fornecedor(-1, "--- TODOS ---");

        if (cbProdutosFiltro != null) {
            cbProdutosFiltro.removeAllItems();
            cbProdutosBI.removeAllItems();

            cbProdutosFiltro.addItem(tP);
            cbProdutosBI.addItem(tP);

            for (Produto p : produtos) {
                cbProdutosFiltro.addItem(p);
                cbProdutosBI.addItem(p);
            }
        }

        if (cbFornecedoresFiltro != null) {
            cbFornecedoresFiltro.removeAllItems();
            cbFornecedoresFiltro.addItem(tF);

            for (Fornecedor f : fornecedores) {
                cbFornecedoresFiltro.addItem(f);
            }
        }

        aplicarFiltrosCompras();
    }

    private void salvarDados(List<?> lista, String arquivo) {
        try {
            repositorioDados.salvar(lista, arquivo);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, "Erro ao gravar no OneDrive: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void carregarDados() {
        try {
            produtos = repositorioDados.carregar(ARQ_PROD, new ArrayList<Produto>());
            fornecedores = repositorioDados.carregar(ARQ_FORN, new ArrayList<Fornecedor>());
            compras = repositorioDados.carregar(ARQ_COMP, new ArrayList<Compra>());
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso ao carregar dados", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RecapApp().setVisible(true));
    }
}

