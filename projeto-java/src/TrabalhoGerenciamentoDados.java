import java.sql.*;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

public class TrabalhoGerenciamentoDados {

    // 6.a - Método de Conexão (Lendo do arquivo local)
    private static Connection conectar() throws SQLException {
        Properties props = new Properties();
        
        try (FileInputStream fis = new FileInputStream("database.properties")) {
            props.load(fis); // Lê o arquivo local
        } catch (IOException e) {
            System.err.println("Erro: Arquivo database.properties não encontrado na raiz do projeto!");
            throw new SQLException("Não foi possível carregar as credenciais.");
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        return DriverManager.getConnection(url, user, password);
    }

    public static void main(String[] args) {
        System.out.println("--- Iniciando Execução do Trabalho Prático ---");

        try (Connection conn = conectar()) {
            System.out.println("[6.a] Conexão com o PostgreSQL estabelecida com sucesso!\n");

            // Limpeza prévia para garantir que o teste rode em um banco "vazio"
            limparBanco(conn);

            // ==========================================
            // 6.b - OPERAÇÕES CRUD (INSERÇÕES)
            // ==========================================
            System.out.println("--- Realizando Inserções (Carga Inicial) ---");
            
            // Inserindo Empresas
            inserirEmpresa(conn, 1, "Fazenda Boa Esperança", "11.111.111/0001-11", "Cocal do Sul");
            inserirEmpresa(conn, 2, "AgroTech Sul", "22.222.222/0001-22", "Pelotas");

            // Inserindo Operadores
            inserirOperador(conn, 10, 1, "João Silva", "CNH12345");
            inserirOperador(conn, 20, 1, "Maria Santos", "CNH67890");
            inserirOperador(conn, 30, 2, "Carlos Souza", "CNH54321");

            // Inserindo Pulverizadores
            inserirPulverizador(conn, 100, 1, "John Deere 4730", 3000.00);
            inserirPulverizador(conn, 200, 2, "Jacto Uniport 3030", 3000.00);

            // Inserindo Registros de Telemetria
            inserirRegistroTelemetria(conn, 1001, 100, 10, -28.6234, -49.3845, 250.50);
            inserirRegistroTelemetria(conn, 1002, 100, 20, -28.6235, -49.3846, 600.00); // Alerta > 500L
            inserirRegistroTelemetria(conn, 1003, 200, 30, -31.7654, -52.3376, 450.00);
            inserirRegistroTelemetria(conn, 1004, 100, 10, -28.6239, -49.3849, 300.00);
            
            System.out.println();

            // ==========================================
            // 6.b - OPERAÇÕES CRUD (UPDATES)
            // ==========================================
            System.out.println("--- Realizando Atualizações (Updates) ---");
            atualizarEmpresa(conn, 1, "Fazenda Boa Esperança - LTDA");
            atualizarOperador(conn, 10, "João da Silva Sauro");
            atualizarPulverizador(conn, 100, 3500.00); // Aumentando capacidade
            atualizarRegistroTelemetria(conn, 1003, 490.00); // Corrigindo volume aplicado
            System.out.println();

            // ==========================================
            // 6.c - EXECUÇÃO DAS VIEWS (Item 4)
            // ==========================================
            System.out.println("--- Executando e Exibindo as Views (Item 4) ---");
            executarViewFrotaEmpresa(conn);
            executarViewRelatorioTelemetria(conn);
            executarViewOperadoresAtivos(conn);
            executarViewAlertaAplicacaoAlta(conn);
            System.out.println();

            // ==========================================
            // 6.c - EXECUÇÃO DAS CONSULTAS COMPLEXAS (Item 5)
            // ==========================================
            System.out.println("--- Executando Consultas Complexas (Item 5) ---");
            consultaVolumeTotalPorEmpresa(conn);
            consultaMediaVolumePorOperador(conn);
            System.out.println();

            // ==========================================
            // 6.b - OPERAÇÕES CRUD (DELETES)
            // ==========================================
            System.out.println("--- Realizando Exclusões (Deletes) ---");
            // Deletando um registro específico de telemetria
            deletarRegistroTelemetria(conn, 1004);
            // Deletando um operador (O banco deve estar com ON DELETE CASCADE para não quebrar)
            deletarOperador(conn, 20); 
            // Deletando um pulverizador
            deletarPulverizador(conn, 200);
            // Deletando uma empresa inteira
            deletarEmpresa(conn, 2);
            
            System.out.println("\n--- Trabalho Executado com Sucesso! ---");

        } catch (SQLException e) {
            System.err.println("Erro na execução do banco de dados: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Método auxiliar para limpar os dados antes de rodar o teste
    private static void limparBanco(Connection conn) throws SQLException {
        String sql = "TRUNCATE TABLE Registro_Telemetria, Pulverizador, Operador, Empresa RESTART IDENTITY CASCADE;";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Banco limpo (vazio) para o início dos testes.");
        }
    }

    // =========================================================================
    // MÉTODOS CRUD: INSERÇÕES (INSERTS)
    // =========================================================================
    
    public static void inserirEmpresa(Connection conn, int id, String nome, String cnpj, String cidade) throws SQLException {
        String sql = "INSERT INTO Empresa (id_empresa, nome, cnpj, cidade) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setString(2, nome);
            pstmt.setString(3, cnpj);
            pstmt.setString(4, cidade);
            pstmt.executeUpdate();
            System.out.println(" > Empresa inserida: " + nome);
        }
    }

    public static void inserirOperador(Connection conn, int id, int idEmpresa, String nome, String cnh) throws SQLException {
        String sql = "INSERT INTO Operador (id_operador, id_empresa, nome, cnh) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setInt(2, idEmpresa);
            pstmt.setString(3, nome);
            pstmt.setString(4, cnh);
            pstmt.executeUpdate();
            System.out.println(" > Operador inserido: " + nome);
        }
    }

    public static void inserirPulverizador(Connection conn, int id, int idEmpresa, String modelo, double capacidade) throws SQLException {
        String sql = "INSERT INTO Pulverizador (id_pulverizador, id_empresa, modelo, capacidade_litros) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setInt(2, idEmpresa);
            pstmt.setString(3, modelo);
            pstmt.setDouble(4, capacidade);
            pstmt.executeUpdate();
            System.out.println(" > Pulverizador inserido: " + modelo);
        }
    }

    public static void inserirRegistroTelemetria(Connection conn, int id, int idPulverizador, int idOperador, double lat, double lon, double volume) throws SQLException {
        String sql = "INSERT INTO Registro_Telemetria (id_registro, id_pulverizador, id_operador, latitude, longitude, volume_applied) VALUES (?, ?, ?, ?, ?, ?)";
        // Nota: Ajuste o nome da coluna final caso no seu script seja volume_aplicado ou volume_applied
        sql = sql.replace("volume_applied", "volume_aplicado"); 
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setInt(2, idPulverizador);
            pstmt.setInt(3, idOperador);
            pstmt.setDouble(4, lat);
            pstmt.setDouble(5, lon);
            pstmt.setDouble(6, volume);
            pstmt.executeUpdate();
            System.out.println(" > Registro Telemetria criado. Volume: " + volume + "L");
        }
    }

    // =========================================================================
    // MÉTODOS CRUD: ATUALIZAÇÕES (UPDATES)
    // =========================================================================

    public static void atualizarEmpresa(Connection conn, int id, String novoNome) throws SQLException {
        String sql = "UPDATE Empresa SET nome = ? WHERE id_empresa = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, novoNome);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
            System.out.println(" >> Empresa ID " + id + " atualizada para: " + novoNome);
        }
    }

    public static void atualizarOperador(Connection conn, int id, String novoNome) throws SQLException {
        String sql = "UPDATE Operador SET nome = ? WHERE id_operador = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, novoNome);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
            System.out.println(" >> Operador ID " + id + " atualizado para: " + novoNome);
        }
    }

    public static void atualizarPulverizador(Connection conn, int id, double novaCapacidade) throws SQLException {
        String sql = "UPDATE Pulverizador SET capacidade_litros = ? WHERE id_pulverizador = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, novaCapacidade);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
            System.out.println(" >> Pulverizador ID " + id + " atualizado com nova capacidade: " + novaCapacidade + "L");
        }
    }

    public static void atualizarRegistroTelemetria(Connection conn, int id, double novoVolume) throws SQLException {
        String sql = "UPDATE Registro_Telemetria SET volume_aplicado = ? WHERE id_registro = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, novoVolume);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
            System.out.println(" >> Registro Telemetria ID " + id + " corrigido para: " + novoVolume + "L");
        }
    }

    // =========================================================================
    // MÉTODOS CRUD: EXCLUSÕES (DELETES)
    // =========================================================================

    public static void deletarEmpresa(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM Empresa WHERE id_empresa = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println(" << Empresa ID " + id + " excluída.");
        }
    }

    public static void deletarOperador(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM Operador WHERE id_operador = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println(" << Operador ID " + id + " excluído.");
        }
    }

    public static void deletarPulverizador(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM Pulverizador WHERE id_pulverizador = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println(" << Pulverizador ID " + id + " excluído.");
        }
    }

    public static void deletarRegistroTelemetria(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM Registro_Telemetria WHERE id_registro = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println(" << Registro Telemetria ID " + id + " excluído.");
        }
    }

    // =========================================================================
    // 6.c - MÉTODOS PARA CONSULTAR AS VIEWS (NATIVE SQL)
    // =========================================================================

    public static void executarViewFrotaEmpresa(Connection conn) throws SQLException {
        System.out.println("\n[View 1] vw_frota_empresa:");
        String sql = "SELECT * FROM vw_frota_empresa";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf(" - Empresa: %s | Modelo: %s | Cap: %.2fL\n", 
                    rs.getString("empresa"), rs.getString("modelo"), rs.getDouble("capacidade_litros"));
            }
        }
    }

    public static void executarViewRelatorioTelemetria(Connection conn) throws SQLException {
        System.out.println("\n[View 2] vw_relatorio_telemetria:");
        String sql = "SELECT * FROM vw_relatorio_telemetria";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf(" - Data/Hora: %s | Máquina: %s | Op: %s | Vol: %.2fL\n", 
                    rs.getTimestamp("data_hora"), rs.getString("pulverizador"), rs.getString("operador"), rs.getDouble("volume_aplicado"));
            }
        }
    }

    public static void executarViewOperadoresAtivos(Connection conn) throws SQLException {
        System.out.println("\n[View 3] vw_operadores_ativos:");
        String sql = "SELECT * FROM vw_operadores_ativos";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf(" - Operador: %s | CNH: %s | Empresa: %s\n", 
                    rs.getString("operador"), rs.getString("cnh"), rs.getString("empresa"));
            }
        }
    }

    public static void executarViewAlertaAplicacaoAlta(Connection conn) throws SQLException {
        System.out.println("\n[View 4] vw_alerta_aplicacao_alta:");
        String sql = "SELECT * FROM vw_alerta_aplicacao_alta";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf(" - !!! ALERTA !!! ID Registro: %d | Vol: %.2fL\n", 
                    rs.getInt("id_registro"), rs.getDouble("volume_aplicado"));
            }
        }
    }

    // =========================================================================
    // 6.c - MÉTODOS PARA AS CONSULTAS COMPLEXAS (NATIVE SQL + AGREGAÇÃO)
    // =========================================================================

    public static void consultaVolumeTotalPorEmpresa(Connection conn) throws SQLException {
        System.out.println("\n[Consulta Complexa 1] Volume Total Aplicado por Empresa:");
        String sql = "SELECT e.nome AS empresa, SUM(rt.volume_aplicado) AS volume_total_litros " +
                     "FROM Empresa e " +
                     "JOIN Pulverizador p ON e.id_empresa = p.id_empresa " +
                     "JOIN Registro_Telemetria rt ON p.id_pulverizador = rt.id_pulverizador " +
                     "GROUP BY e.nome " +
                     "ORDER BY volume_total_litros DESC";
                     
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf(" - %s -> Total Aplicado: %.2f Litros\n", 
                    rs.getString("empresa"), rs.getDouble("volume_total_litros"));
            }
        }
    }

    public static void consultaMediaVolumePorOperador(Connection conn) throws SQLException {
        System.out.println("\n[Consulta Complexa 2] Média de Volume Aplicado por Operador:");
        String sql = "SELECT o.nome AS operador, COUNT(rt.id_registro) as qtd_registros, AVG(rt.volume_aplicado) AS media_aplicacao " +
                     "FROM Operador o " +
                     "JOIN Registro_Telemetria rt ON o.id_operador = rt.id_operador " +
                     "GROUP BY o.nome " +
                     "HAVING COUNT(rt.id_registro) > 0";
                     
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf(" - Operador: %s | Qtd Registros: %d | Média por aplicação: %.2f Litros\n", 
                    rs.getString("operador"), rs.getInt("qtd_registros"), rs.getDouble("media_aplicacao"));
            }
        }
    }
}