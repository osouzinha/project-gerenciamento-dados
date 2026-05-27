-- Consultas Complexas do Sistema de Telemetria (Item 5)

/* ======================================================================
Consulta 1: Volume Total Aplicado por Empresa
- Objetivo: Mostrar o consumo total de insumos de cada cliente do SaaS, 
  agrupando os dados de todos os pulverizadores de uma empresa.
  
- Amostra de Resultado Esperado:
  empresa               | volume_total_litros
  -------------------------------------------
  Fazenda Boa Esperança | 1450.50
  AgroTech Sul          | 890.00
======================================================================
*/
SELECT e.nome AS empresa, SUM(rt.volume_aplicado) AS volume_total_litros
FROM Empresa e
JOIN Pulverizador p ON e.id_empresa = p.id_empresa
JOIN Registro_Telemetria rt ON p.id_pulverizador = rt.id_pulverizador
GROUP BY e.nome
ORDER BY volume_total_litros DESC;


/* ======================================================================
Consulta 2: Média de Volume Aplicado por Operador
- Objetivo: Auditar a eficiência dos motoristas, calculando a média de 
  volume que cada operador aplica por registro de telemetria.
  
- Amostra de Resultado Esperado:
  operador   | qtd_registros | media_aplicacao
  --------------------------------------------
  João Silva | 12            | 210.30
======================================================================
*/
SELECT o.nome AS operador, COUNT(rt.id_registro) as qtd_registros, AVG(rt.volume_aplicado) AS media_aplicacao
FROM Operador o
JOIN Registro_Telemetria rt ON o.id_operador = rt.id_operador
GROUP BY o.nome
HAVING COUNT(rt.id_registro) > 0;