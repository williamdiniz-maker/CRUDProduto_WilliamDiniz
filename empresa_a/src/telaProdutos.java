import java.awt.Font;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class telaProdutos extends JFrame {

    JLabel lblTitulo = new JLabel("Cadastro de Produtos — Empresa A");
    JLabel lblCodigo = new JLabel("Código:");
    JTextField txtCodigo = new JTextField();
    JLabel lblDescricao = new JLabel("Descrição:");
    JTextField txtDescricao = new JTextField();
    JLabel lblPreco = new JLabel("Preço (R$):");
    JTextField txtPreco = new JTextField();
    JLabel lblEstoque = new JLabel("Estoque:");
    JTextField txtEstoque = new JTextField();
    JButton btnSalvar = new JButton("Salvar");
    JButton btnAlterar = new JButton("Alterar");
    JButton btnExcluir = new JButton("Excluir");
    JButton btnLimpar = new JButton("Limpar");
    JButton btnBuscar = new JButton("Buscar");
    JButton btnEstoqueBaixo = new JButton("Estoque baixo");
    JButton btnValorTotal = new JButton("Valor total");
    JLabel lblPesquisa = new JLabel("Pesquisar descrição:");
    JTextField txtPesquisa = new JTextField();
    JButton btnPesquisar = new JButton("Pesquisar");

    String[] colunas = {"ID", "Código", "Descrição", "Preço", "Estoque"};
    DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
        public boolean isCellEditable(int linha, int coluna) {
            return false; // a tabela é só para consulta
        }
    };
    JTable tabela = new JTable(modelo);
    JScrollPane rolagem = new JScrollPane(tabela);

    produtoDao dao = new produtoDao();
    int idSelecionado = 0; 

    public telaProdutos() {
        setTitle("Cadastro de Produtos");
        setSize(640, 470);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        lblTitulo.setBounds( 20, 15, 590, 25);
        lblCodigo.setBounds( 20, 55, 90, 25);
        txtCodigo.setBounds( 110, 55, 120, 25);
        lblDescricao.setBounds(250, 55, 80, 25);
        txtDescricao.setBounds(330, 55, 270, 25);
        lblPreco.setBounds( 20, 90, 90, 25);
        txtPreco.setBounds( 110, 90, 120, 25);
        lblEstoque.setBounds( 250, 90, 80, 25);
        txtEstoque.setBounds( 330, 90, 120, 25);
        btnSalvar.setBounds( 20, 130, 100, 30);
        btnAlterar.setBounds( 130, 130, 100, 30);
        btnExcluir.setBounds( 240, 130, 100, 30);
        btnLimpar.setBounds( 350, 130, 100, 30);
        btnBuscar.setBounds(460, 130, 100, 30);
        btnEstoqueBaixo.setBounds(20, 365, 140, 30);
        btnValorTotal.setBounds(170, 365, 140, 30);
        lblPesquisa.setBounds(20, 175, 125, 25);
        txtPesquisa.setBounds(145, 175, 240, 25);
        btnPesquisar.setBounds(395, 175, 100, 25);
        rolagem.setBounds(20, 210, 580, 185); 

        add(lblTitulo);
        add(lblCodigo);
        add(txtCodigo);
        add(lblDescricao);
        add(txtDescricao);
        add(lblPreco);
        add(txtPreco);
        add(lblEstoque);
        add(txtEstoque);
        add(btnSalvar);
        add(btnAlterar);
        add(btnExcluir);
        add(btnLimpar);
        add(btnBuscar);
        add(btnEstoqueBaixo);
        add(btnValorTotal);
        add(lblPesquisa);
        add(txtPesquisa);
        add(btnPesquisar);
        add(rolagem);
 
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(270);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(70);
 
        btnSalvar.addActionListener(e -> salvar());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());
        btnBuscar.addActionListener(e -> buscar());
        btnEstoqueBaixo.addActionListener(e -> listarEstoqueBaixo());
        btnValorTotal.addActionListener(e -> mostrarValorTotalEstoque());
        btnPesquisar.addActionListener(e -> pesquisarPorDescricao());
        tabela.getSelectionModel().addListSelectionListener(e -> selecionar());

        carregarTabela();
    }

 
    private void carregarTabela() {
        try {
            modelo.setRowCount(0); // apaga as linhas antigas
            List<produto> produtos = dao.listar();
            for (produto p : produtos) {
                 modelo.addRow(new Object[] {
                    p.getId(), p.getCodigo(), p.getDescricao(),
                    String.format("%.2f", p.getPreco()), p.getEstoque()
                });
            }
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }
 
    private void selecionar() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0) {
            idSelecionado = (int) modelo.getValueAt(linha, 0);
            txtCodigo.setText(modelo.getValueAt(linha, 1).toString());
            txtCodigo.setEditable(false); // o código não muda na alteração
            txtDescricao.setText(modelo.getValueAt(linha, 2).toString());
            txtPreco.setText(modelo.getValueAt(linha, 3).toString());
            txtEstoque.setText(modelo.getValueAt(linha, 4).toString());
        }
    } 

    // Lê os campos e monta um Produto (devolve null se algo estiver errado)
    private produto lerCampos() {
        try {
            String codigo = txtCodigo.getText().trim();
            String descricao = txtDescricao.getText().trim();
            double preco = Double.parseDouble(txtPreco.getText().replace(",", "."));
            int estoque = Integer.parseInt(txtEstoque.getText().trim());
            if (codigo.isEmpty() || descricao.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha o código e a descrição.");
                return null;
            }
            return new produto(idSelecionado, codigo, descricao, preco, estoque);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Preço e estoque devem ser números.");
            return null;
        }
    }
    
    private void salvar() {
        produto p = lerCampos();
        if (p == null) return;
        try {
            dao.inserir(p);
            carregarTabela();
            limpar();
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    private void alterar() {
        if (idSelecionado == 0) {
           JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
           return;

        }
        produto p = lerCampos();
        if (p == null) return;
        try {
            dao.atualizar(p);
            carregarTabela();
            limpar();
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    private void excluir() {
    if (idSelecionado == 0) {
       JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
       return;
    }
    int resposta = JOptionPane.showConfirmDialog(this,
            "Excluir o produto " + txtCodigo.getText() + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
    if (resposta == JOptionPane.YES_OPTION) {
       try {
           dao.excluir(idSelecionado);
           carregarTabela();
           limpar();
       } catch (SQLException e) {
           mostrarErro(e);
        }}
    }

    private void limpar() {
        idSelecionado = 0;
        txtCodigo.setEditable(true);
        txtCodigo.setText("");
        txtDescricao.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        tabela.clearSelection();
        txtCodigo.requestFocus();
    }

    private void buscar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o código do produto.");
            txtCodigo.requestFocus();
            return;
        }
        try {
            modelo.setRowCount(0); // limpa a tabela
            produto p = dao.buscarPorCodigo(codigo);
            if (p != null) {
                modelo.addRow(new Object[] {
                    p.getId(), p.getCodigo(), p.getDescricao(),
                    String.format("%.2f", p.getPreco()), p.getEstoque()
                });
                // preenche os campos para edição
                txtCodigo.setText(p.getCodigo());
                txtDescricao.setText(p.getDescricao());
                txtPreco.setText(String.format("%.2f", p.getPreco()));
                txtEstoque.setText(String.valueOf(p.getEstoque()));
                idSelecionado = p.getId();
                txtCodigo.setEditable(false);
            } else {
                JOptionPane.showMessageDialog(this, "Produto não encontrado.");
                limpar();
            }
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    private void listarEstoqueBaixo() {
        String resposta = JOptionPane.showInputDialog(this,
                "Digite o limite de estoque:", "Estoque baixo", JOptionPane.QUESTION_MESSAGE);
        if (resposta == null) return;

        try {
            int limite = Integer.parseInt(resposta.trim());
            if (limite < 0) {
                JOptionPane.showMessageDialog(this, "O limite não pode ser negativo.");
                return;
            }

            modelo.setRowCount(0);
            List<produto> produtos = dao.listarEstoqueBaixo(limite);
            for (produto p : produtos) {
                modelo.addRow(new Object[] {
                    p.getId(), p.getCodigo(), p.getDescricao(),
                    String.format("%.2f", p.getPreco()), p.getEstoque()
                });
            }
            JOptionPane.showMessageDialog(this,
                    produtos.size() + " produto(s) com estoque menor que " + limite + ".");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um limite inteiro válido.");
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    private void mostrarValorTotalEstoque() {
        try {
            double valorTotal = dao.valorTotalEstoque();
            JOptionPane.showMessageDialog(this,
                    String.format("Valor total do estoque: R$ %.2f", valorTotal));
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    private void pesquisarPorDescricao() {
        String trecho = txtPesquisa.getText().trim();
        if (trecho.isEmpty()) {
            carregarTabela();
            return;
        }

        try {
            modelo.setRowCount(0);
            List<produto> produtos = dao.buscarPorDescricao(trecho);
            for (produto p : produtos) {
                modelo.addRow(new Object[] {
                    p.getId(), p.getCodigo(), p.getDescricao(),
                    String.format("%.2f", p.getPreco()), p.getEstoque()
                });
            }
            if (produtos.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Nenhum produto encontrado para: " + trecho);
            }
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    private void mostrarErro(SQLException e) {
        JOptionPane.showMessageDialog(this, "Erro no banco de dados:\n" + e.getMessage());
    }
 
    public static void main(String[] args) {
       telaProdutos tela = new telaProdutos();
       tela.setVisible(true);
    }
}


