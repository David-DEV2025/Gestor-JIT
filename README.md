# Gestor JIT

Aplicativo Desktop para Controle de Estoque (Just-in-Time) - Administração Pública.

## Requisitos

- Java JDK 17 ou superior.
- Gradle instalado (o projeto não inclui Gradle Wrapper).

## Como Rodar

No terminal (raiz do projeto):

```bash
.\run_app.bat
```

Ou via Gradle:

```bash
gradle run
```

### Observações (Windows)

- O arquivo [run_app.bat](file:///c:/Users/David%20Freitas/Documents/Gestor%20JIT/run_app.bat) define `JAVA_HOME` e o caminho do Gradle no `PATH`. Se os caminhos não existirem na sua máquina, ajuste-os no próprio `.bat`.

## Banco de Dados

- SQLite é inicializado automaticamente via [DatabaseUtil](file:///c:/Users/David%20Freitas/Documents/Gestor%20JIT/src/main/java/com/gestorjit/util/DatabaseUtil.java).
- Caminho padrão do arquivo:
  - `%APPDATA%\GestorJIT\gestorjit.db` (Windows)

## Comandos úteis

```bash
gradle build
gradle test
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

### 7. Limpeza e Conservação

- Cadastro de ambientes e tarefas.
- Escalas (alocação de tarefas por servidor).
- Registro de execução com consumo de materiais.
- Fluxograma (Kanban) por servidor.
- Exportação CSV (consumo e execuções vs planejadas).

## Credenciais

- **Usuário**: admin
- **Senha**: admin123

## Tecnologias

- JavaFX 17
- SQLite-JDBC
- OpenPDF (Relatórios)
- Apache POI (Excel)
- Ikonli (Ícones)
