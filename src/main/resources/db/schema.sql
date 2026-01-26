-- Tabela de Usuários
CREATE TABLE IF NOT EXISTS tb_usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    usuario TEXT NOT NULL UNIQUE,
    senha TEXT NOT NULL, -- Senha deve ser armazenada como Hash
    perfil TEXT DEFAULT 'ADMIN'
);

-- Tabela de Materiais
CREATE TABLE IF NOT EXISTS tb_materiais (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo TEXT UNIQUE,
    descricao TEXT NOT NULL,
    unidade TEXT NOT NULL,
    estoque_minimo INTEGER DEFAULT 0,
    estoque_maximo INTEGER DEFAULT 0, -- Novo: Estoque máximo para alertas
    estoque_fisico_total INTEGER DEFAULT 0, -- Saldo Real Disponível para uso imediato
    saldo_empenho INTEGER DEFAULT 0, -- Saldo Virtual (Previsão de Aquisição Restante)
    saldo_suprimento INTEGER DEFAULT 0, -- Estatístico: quanto entrou via suprimento (ou saldo separado se necessário)
    valor_unitario_estimado REAL,
    quantidade_por_embalagem INTEGER DEFAULT 1 -- Quantidade de unidades por embalagem (1 para itens unitários)
);

-- Tabela de Entradas (Histórico)
CREATE TABLE IF NOT EXISTS tb_entradas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    material_id INTEGER NOT NULL,
    tipo TEXT NOT NULL, -- 'EMPENHO' (Ata) ou 'SUPRIMENTO' (Compra Direta)
    data_entrada TEXT NOT NULL,
    quantidade_entrada INTEGER NOT NULL,
    valor_unitario REAL,
    valor_total REAL,
    FOREIGN KEY(material_id) REFERENCES tb_materiais(id)
);

-- Tabela de Saídas (Histórico) - Saída Normal (sempre do estoque físico)
CREATE TABLE IF NOT EXISTS tb_saidas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    material_id INTEGER NOT NULL,
    data_saida TEXT NOT NULL,
    quantidade_saida INTEGER NOT NULL,
    usuario_id INTEGER, -- Quem requisitou ou registrou
    observacao TEXT,
    FOREIGN KEY(material_id) REFERENCES tb_materiais(id),
    FOREIGN KEY(usuario_id) REFERENCES tb_usuarios(id)
);

-- Tabela de Empresas (Terceirizados)
CREATE TABLE IF NOT EXISTS tb_empresas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    razao_social TEXT NOT NULL UNIQUE,
    ativo INTEGER DEFAULT 1
);

-- Tabela de Funcionários
CREATE TABLE IF NOT EXISTS tb_funcionarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    matricula TEXT,
    terceirizado INTEGER DEFAULT 0, -- 0 = interno, 1 = terceirizado
    empresa_id INTEGER,
    ativo INTEGER DEFAULT 1,
    FOREIGN KEY(empresa_id) REFERENCES tb_empresas(id)
);

-- Tabela de Ferramentas
CREATE TABLE IF NOT EXISTS tb_ferramentas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo TEXT UNIQUE,
    descricao TEXT NOT NULL,
    bem_patrimonial INTEGER DEFAULT 0, -- 0 = Uso Comum, 1 = BP
    numero_bp TEXT, -- Número do Bem Patrimonial (se aplicável)
    quantidade_total INTEGER DEFAULT 0,
    quantidade_disponivel INTEGER DEFAULT 0,
    status TEXT DEFAULT 'DISPONIVEL' -- DISPONIVEL, EM_USO, BAIXADA
);

-- Entradas de Compras de Ferramentas
CREATE TABLE IF NOT EXISTS tb_compras_ferramentas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ferramenta_id INTEGER NOT NULL,
    data_compra TEXT NOT NULL,
    quantidade INTEGER NOT NULL,
    valor_total REAL,
    observacao TEXT,
    FOREIGN KEY(ferramenta_id) REFERENCES tb_ferramentas(id)
);

-- Baixas de Ferramentas (Desgaste normal ou mal uso)
CREATE TABLE IF NOT EXISTS tb_baixas_ferramentas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ferramenta_id INTEGER NOT NULL,
    funcionario_id INTEGER,
    data_baixa TEXT NOT NULL,
    quantidade INTEGER NOT NULL,
    motivo TEXT NOT NULL, -- DESGASTE_NORMAL, MAL_USO
    observacao TEXT,
    FOREIGN KEY(ferramenta_id) REFERENCES tb_ferramentas(id),
    FOREIGN KEY(funcionario_id) REFERENCES tb_funcionarios(id)
);

-- Sequências para numeração única
CREATE TABLE IF NOT EXISTS tb_sequencias (
    chave TEXT PRIMARY KEY,
    valor INTEGER NOT NULL
);

-- Histórico de Backups
CREATE TABLE IF NOT EXISTS tb_backups (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    data_hora TEXT NOT NULL,
    path TEXT NOT NULL
);

-- Tabela de Pedidos de Liquidação de Empenho
CREATE TABLE IF NOT EXISTS tb_pedidos_liquidacao (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    numero_liquidacao INTEGER UNIQUE,
    material_id INTEGER NOT NULL,
    quantidade INTEGER NOT NULL,
    data_pedido TEXT NOT NULL,
    entrada_fisica_imediata INTEGER DEFAULT 0, -- 0 = Aguarda recebimento, 1 = Imediata
    data_entrada_fisica TEXT, -- Preenchida quando recebido
    status TEXT DEFAULT 'PENDENTE', -- PENDENTE, RECEBIDO
    observacao TEXT,
    usuario_id INTEGER,
    FOREIGN KEY(material_id) REFERENCES tb_materiais(id),
    FOREIGN KEY(usuario_id) REFERENCES tb_usuarios(id)
);

-- Tabela de Saídas por Desperdício
CREATE TABLE IF NOT EXISTS tb_saidas_desperdicio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    material_id INTEGER NOT NULL,
    quantidade INTEGER NOT NULL,
    data_saida TEXT NOT NULL,
    motivo TEXT NOT NULL, -- VENCIDO, ESTRAGADO, MOFADO, DANIFICADO, OUTRO
    justificativa TEXT NOT NULL,
    usuario_id INTEGER,
    FOREIGN KEY(material_id) REFERENCES tb_materiais(id),
    FOREIGN KEY(usuario_id) REFERENCES tb_usuarios(id)
);

-- Tabela de Requisições de Ferramentas
CREATE TABLE IF NOT EXISTS tb_requisicoes_ferramenta (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ferramenta_id INTEGER NOT NULL,
    funcionario_id INTEGER NOT NULL,
    data_retirada TEXT NOT NULL,
    data_devolucao TEXT,
    termo_aceito INTEGER DEFAULT 0, -- 1 = Assinado/Aceito
    status TEXT DEFAULT 'EM_USO', -- EM_USO, DEVOLVIDO, EXTRAVIADO
    observacao TEXT,
    FOREIGN KEY(ferramenta_id) REFERENCES tb_ferramentas(id),
    FOREIGN KEY(funcionario_id) REFERENCES tb_funcionarios(id)
);

-- Tabela de Pedidos de Compra
CREATE TABLE IF NOT EXISTS tb_pedidos_compra (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    numero_pedido INTEGER UNIQUE,
    data_geracao TEXT NOT NULL,
    status TEXT DEFAULT 'RASCUNHO', -- RASCUNHO, ENVIADO, CONCLUIDO
    observacao TEXT,
    gerado_automaticamente INTEGER DEFAULT 0
);

-- Tabela de Itens do Pedido de Compra
CREATE TABLE IF NOT EXISTS tb_itens_pedido_compra (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    pedido_id INTEGER NOT NULL,
    material_id INTEGER NOT NULL,
    quantidade_sugerida INTEGER NOT NULL,
    quantidade_final INTEGER,
    justificativa TEXT, -- Obrigatória se adicionado manualmente com estoque ok
    FOREIGN KEY(pedido_id) REFERENCES tb_pedidos_compra(id),
    FOREIGN KEY(material_id) REFERENCES tb_materiais(id)
);

-- ===================== MÓDULO: LIMPEZA E CONSERVAÇÃO =====================

CREATE TABLE IF NOT EXISTS tb_limpeza_ambientes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo TEXT NOT NULL UNIQUE,
    descricao TEXT NOT NULL,
    setor TEXT,
    ativo INTEGER DEFAULT 1
);

CREATE TABLE IF NOT EXISTS tb_limpeza_tarefas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ambiente_id INTEGER NOT NULL,
    tipo TEXT NOT NULL,
    frequencia_diaria INTEGER NOT NULL DEFAULT 1,
    tempo_estimado_min INTEGER,
    observacoes TEXT,
    ativo INTEGER DEFAULT 1,
    FOREIGN KEY(ambiente_id) REFERENCES tb_limpeza_ambientes(id)
);

CREATE TABLE IF NOT EXISTS tb_limpeza_escalas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    data_inicio TEXT NOT NULL,
    data_fim TEXT,
    criado_em TEXT NOT NULL,
    criado_por_usuario_id INTEGER,
    ativo INTEGER DEFAULT 1,
    FOREIGN KEY(criado_por_usuario_id) REFERENCES tb_usuarios(id)
);

CREATE TABLE IF NOT EXISTS tb_limpeza_escala_itens (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    escala_id INTEGER NOT NULL,
    tarefa_id INTEGER NOT NULL,
    funcionario_id INTEGER NOT NULL,
    data_inicio TEXT NOT NULL,
    data_fim TEXT,
    substituto_funcionario_id INTEGER,
    observacao TEXT,
    criado_em TEXT NOT NULL,
    criado_por_usuario_id INTEGER,
    ativo INTEGER DEFAULT 1,
    FOREIGN KEY(escala_id) REFERENCES tb_limpeza_escalas(id),
    FOREIGN KEY(tarefa_id) REFERENCES tb_limpeza_tarefas(id),
    FOREIGN KEY(funcionario_id) REFERENCES tb_funcionarios(id),
    FOREIGN KEY(substituto_funcionario_id) REFERENCES tb_funcionarios(id),
    FOREIGN KEY(criado_por_usuario_id) REFERENCES tb_usuarios(id)
);

CREATE TABLE IF NOT EXISTS tb_limpeza_auditoria (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    escala_id INTEGER,
    acao TEXT NOT NULL,
    detalhes TEXT,
    data_hora TEXT NOT NULL,
    usuario_id INTEGER,
    FOREIGN KEY(escala_id) REFERENCES tb_limpeza_escalas(id),
    FOREIGN KEY(usuario_id) REFERENCES tb_usuarios(id)
);

CREATE TABLE IF NOT EXISTS tb_limpeza_execucoes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    escala_item_id INTEGER,
    tarefa_id INTEGER NOT NULL,
    ambiente_id INTEGER NOT NULL,
    executor_funcionario_id INTEGER NOT NULL,
    data_hora TEXT NOT NULL,
    observacao TEXT,
    divergencia TEXT,
    usuario_id INTEGER,
    FOREIGN KEY(escala_item_id) REFERENCES tb_limpeza_escala_itens(id),
    FOREIGN KEY(tarefa_id) REFERENCES tb_limpeza_tarefas(id),
    FOREIGN KEY(ambiente_id) REFERENCES tb_limpeza_ambientes(id),
    FOREIGN KEY(executor_funcionario_id) REFERENCES tb_funcionarios(id),
    FOREIGN KEY(usuario_id) REFERENCES tb_usuarios(id)
);

CREATE TABLE IF NOT EXISTS tb_limpeza_consumos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    execucao_id INTEGER NOT NULL,
    saida_id INTEGER NOT NULL,
    material_id INTEGER NOT NULL,
    quantidade_unidades INTEGER NOT NULL,
    data_hora TEXT NOT NULL,
    FOREIGN KEY(execucao_id) REFERENCES tb_limpeza_execucoes(id),
    FOREIGN KEY(saida_id) REFERENCES tb_saidas(id),
    FOREIGN KEY(material_id) REFERENCES tb_materiais(id)
);

-- Inserir usuário Admin padrão se não existir (senha: admin123 - hash fictício para exemplo, implementar hash real)
INSERT OR IGNORE INTO tb_usuarios (nome, usuario, senha, perfil) 
VALUES ('Administrador', 'admin', 'admin123', 'ADMIN');

