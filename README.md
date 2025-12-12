# Gestor JIT

Aplicativo Desktop para Controle de Estoque (Just-in-Time) - Administração Pública.

## Requisitos

- Java JDK 17 ou superior.
- Gradle (opcional se usar wrapper, recomendado instalar).

## Como Rodar

1. Backend: Java + SQLite
2. Frontend: JavaFX

No terminal (raiz do projeto):

```bash
run_app.bat
```

Ou se preferir via gradle direto:

```bash
gradle run
```

## Funcionalidades Principais

### 1. Gestão de Estoque

- **Entrada de Materiais**:
  - **Empenho (SQE)**: Registra apenas a previsão orçamentária (Saldo Quota de Empenho). Não afeta o físico.
  - **Suprimento**: Entrada direta no estoque físico (Doação, Compra Direta).
- **Saída de Materiais**:
  - Debita sempre do estoque físico.
  - Opcionalmente, pode-se registrar saída por **Desperdício** com justificativa obrigatória.

### 2. Fluxo de Liquidação

- Transforma Saldo de Empenho (SQE) em Estoque Físico.
- **Pedido de Liquidação**: Solicita material ao fornecedor (debita SQE).
- **Recebimento**: Confirma a chegada física do material (credita Físico).

### 3. Controle de Ferramentas

- Cadastro de Ferramentas (Bens Patrimoniais ou Uso Comum).
- **Empréstimo**: Registra saída temporária para funcionário, com geração de Termo de Responsabilidade.
- **Devolução**: Baixa o empréstimo e retorna ferramenta ao estoque.

### 4. Pedido de Compras

- Geração automática de pedidos baseado no **Estoque Mínimo**.
- Adição manual de itens com justificativa.
- Exportação monitorada.

### 5. Cadastros Gerais

- **Funcionários**: Internos (Matrícula) e Terceirizados (Vínculo com Empresa).
- **Empresas**: Parceiras para alocação de terceirizados.

### 6. Relatórios

- Estoque (Geral, Mínimo, Máximo).
- Desperdícios e Avarias.
- Ferramentas em Uso.
- Entradas e Saídas detalhadas.
- Exportação em **PDF** e **Excel**.

## Credenciais

- **Usuário**: admin
- **Senha**: admin123

## Tecnologias

- JavaFX 17
- SQLite-JDBC
- OpenPDF (Relatórios)
- Apache POI (Excel)
- Ikonli (Ícones)
