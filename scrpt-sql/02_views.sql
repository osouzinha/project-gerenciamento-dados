-- Criação de 4 Views para o Sistema de Telemetria (Item 4)

-- View 1: Frota de Pulverizadores por Empresa
CREATE VIEW vw_frota_empresa AS
SELECT e.nome AS empresa, p.modelo, p.capacidade_litros
FROM Pulverizador p
JOIN Empresa e ON p.id_empresa = e.id_empresa;

-- View 2: Relatório Completo de Telemetria
CREATE VIEW vw_relatorio_telemetria AS
SELECT rt.data_hora, p.modelo AS pulverizador, o.nome AS operador, rt.volume_aplicado
FROM Registro_Telemetria rt
JOIN Pulverizador p ON rt.id_pulverizador = p.id_pulverizador
JOIN Operador o ON rt.id_operador = o.id_operador;

-- View 3: Operadores Ativos (Lista operadores e suas respectivas empresas)
CREATE VIEW vw_operadores_ativos AS
SELECT o.nome AS operador, o.cnh, e.nome AS empresa
FROM Operador o
JOIN Empresa e ON o.id_empresa = e.id_empresa;

-- View 4: Alerta de Aplicação (Registros onde o volume aplicado foi alto, > 500L)
CREATE VIEW vw_alerta_aplicacao_alta AS
SELECT id_registro, data_hora, volume_aplicado 
FROM Registro_Telemetria
WHERE volume_aplicado > 500.00;