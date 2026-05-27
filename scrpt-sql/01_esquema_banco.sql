-- Criação das tabelas do Sistema de Telemetria (Item 3)

CREATE TABLE Empresa (
    id_empresa SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cnpj VARCHAR(18) UNIQUE NOT NULL,
    cidade VARCHAR(100)
);

CREATE TABLE Operador (
    id_operador SERIAL PRIMARY KEY,
    id_empresa INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    cnh VARCHAR(20) UNIQUE,
    FOREIGN KEY (id_empresa) REFERENCES Empresa(id_empresa) ON DELETE CASCADE
);

CREATE TABLE Pulverizador (
    id_pulverizador SERIAL PRIMARY KEY,
    id_empresa INT NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    capacidade_litros NUMERIC(10,2) NOT NULL,
    FOREIGN KEY (id_empresa) REFERENCES Empresa(id_empresa) ON DELETE CASCADE
);

CREATE TABLE Registro_Telemetria (
    id_registro SERIAL PRIMARY KEY,
    id_pulverizador INT NOT NULL,
    id_operador INT NOT NULL,
    data_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    latitude NUMERIC(10,6),
    longitude NUMERIC(10,6),
    volume_aplicado NUMERIC(8,2) NOT NULL,
    FOREIGN KEY (id_pulverizador) REFERENCES Pulverizador(id_pulverizador) ON DELETE CASCADE,
    FOREIGN KEY (id_operador) REFERENCES Operador(id_operador) ON DELETE CASCADE
);