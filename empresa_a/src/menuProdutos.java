import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class menuProdutos {
    static Scanner teclado = new Scanner(System.in);
    static produtoDao dao = new produtoDao();

    public static void main(String[] args) {
    int opcao;
    do {
    System.out.println();
    System.out.println("=== PRODUTOS — EMPRESA A ===");
    System.out.println("1-Cadastrar 2-Listar 3-Alterar 4-Excluir 5-Buscar por código 6-Estoque baixo 7-Valor total do estoque 0-Sair");
    opcao = lerInteiro("Opção: ");

    try {
        switch (opcao) {
            case 1:
                cadastrar();
                break;
            case 2:
                listar();
                break;
            case 3:
                alterar();
                break;
            case 4:
                excluir();
                break;
            case 5:
                buscarPorCodigo();
                break;
            case 6:
                listarEstoqueBaixo();
                break;
            case 7:
                mostrarValorTotalEstoque();
                break;
            case 0:
                System.out.println("Fim do programa.");
                break;
            default:
                 System.out.println("Opção inválida.");

               }
           } catch (SQLException e) {
                System.out.println("Erro no banco de dados: " + e.getMessage());
        }
    } while (opcao != 0);}

   static void cadastrar() throws SQLException {
        String codigo = lerTexto("Código: ");
        String descricao = lerTexto("Descrição: ");
        double preco = lerDecimal("Preço (R$): ");
        int estoque = lerInteiro("Estoque: ");

        produto p = new produto(0, codigo, descricao, preco, estoque);
        dao.inserir(p);
        System.out.println("Produto cadastrado!");
    }

    static void listar() throws SQLException {
        List<produto> produtos = dao.listar();
        System.out.printf("%-4s %-9s %-28s %10s %8s%n",
                 "ID", "Código", "Descrição", "Preço", "Estoque");
        for (produto p : produtos) {
             System.out.printf("%-4d %-9s %-28s %10.2f %8d%n",
                     p.getId(), p.getCodigo(), p.getDescricao(),
                     p.getPreco(), p.getEstoque());
        }
         System.out.println(produtos.size() + " produto(s).");

     }

     static void alterar() throws SQLException {
        int id = lerInteiro("ID do produto: ");
        String descricao = lerTexto("Nova descrição: ");
        double preco = lerDecimal("Novo preço (R$): ");
        int estoque = lerInteiro("Novo estoque: ");
        produto p = new produto(id, "", descricao, preco, estoque);
        if (dao.atualizar(p) > 0) {
           System.out.println("Produto alterado!");
        } else {
            System.out.println("Nenhum produto com o ID " + id + ".");
        }
    }

    static void excluir() throws SQLException {
        int id = lerInteiro("ID do produto: ");
        String resposta = lerTexto("Confirma a exclusão (S/N)? ");
        if (resposta.equalsIgnoreCase("S")) {
           if (dao.excluir(id) > 0) {
              System.out.println("Produto excluído!");
           } else {
               System.out.println("Nenhum produto com o ID " + id + ".");
           }
        }
    }

    static void buscarPorCodigo() throws SQLException {
        String codigo = lerTexto("Código do produto: ");
        produto p = dao.buscarPorCodigo(codigo);
        if (p == null) {
            System.out.println("Produto não encontrado.");
        } else {
            System.out.printf("ID: %d | Código: %s | Descrição: %s | Preço: %.2f | Estoque: %d%n",
                    p.getId(), p.getCodigo(), p.getDescricao(),
                    p.getPreco(), p.getEstoque());
        }
    }

    static void listarEstoqueBaixo() throws SQLException {
        int limite = lerInteiro("Limite de estoque: ");
        List<produto> produtos = dao.listarEstoqueBaixo(limite);

        System.out.printf("%-4s %-9s %-28s %10s %8s%n",
                "ID", "Código", "Descrição", "Preço", "Estoque");
        for (produto p : produtos) {
            System.out.printf("%-4d %-9s %-28s %10.2f %8d%n",
                    p.getId(), p.getCodigo(), p.getDescricao(),
                    p.getPreco(), p.getEstoque());
        }
        System.out.println(produtos.size() + " produto(s).");
    }

    static void mostrarValorTotalEstoque() throws SQLException {
        double valorTotal = dao.valorTotalEstoque();
        System.out.printf("Valor total do estoque: R$ %,.2f%n", valorTotal);
    }

    static String lerTexto(String pergunta) {
       System.out.print(pergunta);
       return teclado.nextLine().trim();
    }

    static int lerInteiro(String pergunta) {
       while (true) {
           try {
               return Integer.parseInt(lerTexto(pergunta));
           } catch (NumberFormatException e) {
               System.out.println("Digite um número inteiro.");
           }
        }
    }

    static double lerDecimal(String pergunta) {
        while (true) {
           try {
               return Double.parseDouble(lerTexto(pergunta).replace(",", "."));
           } catch (NumberFormatException e) {
               System.out.println("Digite um número, por exemplo 37,50.");
           }
        }
    }
  }








































