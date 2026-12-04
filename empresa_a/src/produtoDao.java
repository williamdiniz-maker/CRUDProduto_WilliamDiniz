import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class produtoDao {
    // C — Create: cadastra um produto novo
      public void inserir(produto p) throws SQLException {
         String sql = "INSERT INTO produto (codigo, descricao, preco, estoque) "
                    + "VALUES (?, ?, ?, ?)";
         try (Connection con = conexao.getConexao();
              PreparedStatement ps = con.prepareStatement(sql)) {
             ps.setString(1, p.getCodigo());
             ps.setString(2, p.getDescricao());
             ps.setDouble(3, p.getPreco());
             ps.setInt(4, p.getEstoque());
             ps.executeUpdate();
        }
    }

    public List<produto> listar() throws SQLException {
        List<produto> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, descricao, preco, estoque "
                + "FROM produto ORDER BY codigo";
        try (Connection con = conexao.getConexao();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
          while (rs.next()) {
            produto p = new produto(
                rs.getInt("id"),
                rs.getString("codigo"),
                rs.getString("descricao"),
                rs.getDouble("preco"),
                rs.getInt("estoque"));
            lista.add(p);
            
        }      
     }
     return lista;

   }  
   public int atualizar(produto p) throws SQLException{
    String sql = "UPDATE produto SET descricao = ?, preco = ?, estoque = ?" 
              + "WHERE id = ?";
    try (Connection con = conexao.getConexao();
        PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getDescricao());
            ps.setDouble(2, p.getPreco());
            ps.setInt(3, p.getEstoque());
            ps.setInt(4, p.getId());
            return ps.executeUpdate();
        }        
    }

    public int excluir(int id) throws SQLException {
       String sql = "DELETE FROM produto WHERE id = ?";
       try (Connection con = conexao.getConexao();
            PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate();
     }
    }
    
    public produto buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT id, codigo, descricao, preco, estoque "
                + "FROM produto WHERE codigo = ?";
        try (Connection con = conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new produto(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque"));
                }
            }
        }
        return null;
    }
    
    public List<produto> listarEstoqueBaixo(int limite) throws SQLException {
        List<produto> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, descricao, preco, estoque "
                + "FROM produto WHERE estoque < ? ORDER BY estoque ASC";
        try (Connection con = conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new produto(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")));
                }
            }
        }
        return lista;
    }
    
    public double valorTotalEstoque() throws SQLException {
        String sql = "SELECT SUM(preco * estoque) AS valor_total FROM produto";
        try (Connection con = conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("valor_total");
            }
        }
        return 0.0;
    }
    
    public List<produto> buscarPorDescricao(String trecho) throws SQLException {
        List<produto> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, descricao, preco, estoque "
                + "FROM produto WHERE descricao LIKE ? ORDER BY descricao";
        try (Connection con = conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + trecho + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new produto(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")));
                }
            }
        }
        return lista;
    }
}