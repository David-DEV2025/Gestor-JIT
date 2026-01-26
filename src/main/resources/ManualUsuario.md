# Manual do Usuário — Gestor JIT

Este manual está no formato de perguntas e respostas para facilitar o uso do aplicativo Gestor JIT.

---

## Como faço login no sistema?
Resposta: Abra o aplicativo, informe seu `Usuário` e `Senha` na tela de login e clique em **ACESSAR SISTEMA**. Mensagens de erro aparecem em vermelho; verifique as credenciais. Em caso de sucesso, a janela principal será exibida.

## Como recupero minha senha?
Resposta: Na tela de login, clique em **Esqueci a senha** e siga as instruções (informe usuário ou e‑mail conforme solicitado). Siga o e‑mail ou as instruções exibidas para redefinir a senha.

## Como criar uma nova conta de usuário?
Resposta: Na tela de login clique em **Criar conta**, preencha o formulário de cadastro e envie. Se o sistema requer aprovação, contate o administrador.

## Como faço logout?
Resposta: No menu lateral clique em **Sair**. O sistema terminará a sessão e retornará à tela de login.

## Como alterar minha senha enquanto estou logado?
Resposta: Acesse seu perfil ou a tela de configurações de usuário, escolha **Alterar senha**, informe a senha atual e a nova senha e confirme.

## Como navegar entre as telas (Dashboard, Estoque, Relatórios etc.)?
Resposta: Use a barra lateral esquerda. Cada botão abre a respectiva view no painel central (Ex.: **📦 Estoque / Materiais**, **📊 Relatórios**).

## O que vejo na tela de Início / Dashboard?
Resposta: A tela inicial exibe a logo do Gestor JIT à esquerda e os indicadores de **Estoque Físico**, **Saldo de Empenho**, **Desperdício** e **Ferramentas em uso**. Abaixo dos indicadores há gráficos de linhas e pizza para análise rápida. Não há barra de rolagem nessa página.

## Como cadastrar e gerir ferramentas?
Resposta: Em **🔧 Ferramentas / BP**:
- Aba **Cadastro de Ferramentas**: informe código, descrição, se é bem patrimonial (BP), número do BP e quantidade. Use “Registrar Entrada (Compra)” para repor estoque de ferramentas.
- Aba **Empréstimo / Devolução**: selecione a ferramenta e o funcionário, aceite o termo e clique em “Registrar Saída”. Para devolver, clique em “Devolver” na tabela de empréstimos.
- Aba **Baixa por Desperdício**: registre baixa por “Desgaste normal” ou “Mal uso”. Em mal uso, é gerada uma declaração em PDF de ciência de desconto.

## Como tornar Funcionários e Empresas inativos?
Resposta: Em **👥 Cadastro de Pessoas**, na lista de **Funcionários** e **Empresas**, use o botão **Inativar/Ativar** na coluna Ações para alterar o status. Os registros inativos permanecem no histórico.

## Como gerar pedidos de compras (materiais e ferramentas)?
Resposta: Em **🛒 Pedido de Compras**:
- Aba **Materiais**: clique em “Gerar Pedido Automático (Estoque Mínimo)” para criar um pedido com itens abaixo do mínimo.
- Aba **Ferramentas**: visualiza ferramentas com disponibilidade zero e permite exportar uma sugestão em PDF para reposição.

## Como visualizar os painéis de status?
Resposta: Em **📈 Painéis de Status** há abas para:
- **Empenho**: saldo de empenho e estoque físico por item.
- **Ferramentas**: total e disponíveis.
- **Funcionários**: ativos e inativos.
- **Estoque Físico**: visão consolidada por item.

## Como emitir relatórios e exportar para Excel?
Resposta: Em **📊 Relatórios**, gere PDFs e planilhas Excel (.xlsx) com cabeçalho centralizado (logo e título), tabelas com cabeçalhos em cinza, números com milhares e duas casas decimais, margens de 1 cm e numeração de páginas. Nas planilhas Excel os dados têm efeito régua (linhas alternadas) e rodapé com página “P/N”.

## Como cadastrar um novo material no estoque?
Resposta: Menu → **Estoque / Materiais** → clique em **Novo**. Preencha campos obrigatórios (`código`, `descrição`, `unidade`, `estoque mínimo`, etc.) e salve.

## Como editar dados de um material?
Resposta: Em **Estoque / Materiais** selecione o item e clique em **Editar** (ou dê duplo clique), altere os campos e salve.

## Como excluir um material?
Resposta: Em **Estoque / Materiais** selecione o item e clique em **Excluir**. Confirme a ação. Verifique vínculos antes de excluir (entradas/saídas/relatórios).

## Como registrar uma entrada (compra / suprimento / empenho)?
Resposta: Menu → **Registrar Entrada**. Selecione material, informe `quantidade`, `tipo` (EMPENHO/SUPRIMENTO), `data`, `valor unitário` e confirme. O estoque será atualizado.

## Como registrar uma saída (requisição)?
Resposta: Menu → **Saída / Requisição**. Selecione material, informe `quantidade`, `data`, `usuário` solicitante e observações. Confirme para reduzir o estoque físico.

## Como registrar devolução ou retorno de material?
Resposta: Registre uma nova entrada correspondente à devolução (ou utilize a opção de devolução no módulo de ferramentas, se disponível), informando responsável e motivo.

## Como lançar baixa por desperdício?
Resposta: Menu → **Baixa por Desperdício**. Selecione material, informe quantidade, motivo e confirme. Será criada baixa no histórico.

## Como registrar liquidação de empenho?
Resposta: Menu → **Liquidação de Empenho**. Selecione o empenho/registro relacionado, informe valores e confirme. Isso atualizará os saldos associados.

## Como gerenciar ferramentas (empréstimo / devolução)?
Resposta: Menu → **Ferramentas / BP**. Para emprestar: selecione a ferramenta, registre usuário, data e prazo. Para devolver: localize o empréstimo ativo e registre a devolução.

## Como gerar um pedido de compra?
Resposta: Menu → **Pedido de Compras**. Selecione os materiais, quantidades e fornecedor, gere o pedido e salve. Use exportação/impressão conforme necessário.

## Como emitir relatórios em PDF?
Resposta: Menu → **Relatórios** → escolha o tipo de relatório (Ex.: Estoque, Saídas) → clique em **Gerar PDF**. O sistema criará o arquivo na pasta de saída configurada.

## Como exportar relatórios para Excel (XLSX)?
Resposta: Na tela de relatórios escolha **Exportar Excel** (ou similar). O sistema gera um arquivo XLSX com os dados solicitados.

## Onde os relatórios são salvos?
Resposta: O caminho é exibido após a geração. Por padrão os relatórios são salvos na pasta do aplicativo ou subpasta `reports/`.

## Como verificar histórico de entradas e saídas?
Resposta: Em **Estoque / Materiais** ou **Relatórios** filtre por Entradas/Saídas e informe intervalo de datas; visualize ou exporte o histórico.

## Como consultar materiais abaixo do estoque mínimo?
Resposta: Use o filtro de estoque ou gere o relatório **Estoque Mínimo / Crítico** para listar itens que precisam reposição.

## Como buscar usuários ou cadastros de pessoas?
Resposta: Menu → **Cadastro de Pessoas**. Use o campo de busca por nome, CPF/CNPJ ou outro identificador.

## Como cadastrar/editar empresa (fornecedor)?
Resposta: Em **Cadastro de Pessoas** selecione a aba de empresas, clique em **Novo**, preencha e salve. Para editar, selecione e altere dados.

## Como criar perfis e permissões?
Resposta: Ao cadastrar/editar usuário, ajuste o campo `perfil` (ex.: ADMIN). Perfis controlam acesso a recursos. Para regras avançadas, ajuste o back-end.

## Como configurar parâmetros do sistema?
Resposta: Verifique tela de configurações (se disponível). Parâmetros comuns: caminho de relatórios, e-mail SMTP, alertas de estoque.

## Como visualizar alertas críticos?
Resposta: O sistema pode exibir alertas ao iniciar e na barra de status. Use o serviço de alertas para listar itens críticos.

## Como imprimir documentos (Pedidos, Relatórios)?
Resposta: Gere o PDF e use o visualizador para imprimir, ou utilize a opção **Imprimir** quando disponível.

## O que fazer quando uma ação falha?
Resposta: Verifique a mensagem de erro exibida e os logs em `build/reports/problems/` ou arquivos `error_log*.txt`. Anote a mensagem e contate suporte com detalhes.

## Como fazer backup e restaurar o banco de dados?
Resposta: O banco é o arquivo `gestor_jit.db`. Para backup, pare o app e copie o arquivo. Para restaurar, substitua o arquivo e reinicie.

## Como atualizar imagem/logo do aplicativo?
Resposta: Substitua `resources/images/logo.JIT.png` e reinicie o aplicativo. Atualize `css` se necessário.

## Como personalizar o CSS?
Resposta: Edite `resources/css/styles.css`. As classes já aplicadas incluem: `login-card`, `dashboard-root`, `menu-sidebar`, `menu-button`.

## Como gerar e interpretar logs?
Resposta: Logs aparecem no console e em `build/reports/problems/` e arquivos `error_log*.txt`. Verifique stack traces e timestamps.

## Como resolver erro “No suitable driver found for jdbc:sqlite”?
Resposta: Confirme que o JAR `sqlite-jdbc` está em `lib/` e incluído no classpath da execução.

## Como exportar dados para outro sistema?
Resposta: Use exportação para Excel/CSV via relatórios e importe no outro sistema.

## Como solicitar suporte ou sugerir melhorias?
Resposta: Envie: versão do app, passos para reproduzir, logs e prints para a equipe de suporte ou abra um issue no repositório.

---

### Boas práticas
- Faça backup antes de operações em lote.
- Teste mudanças em ambiente de homologação.
- Mantenha registros de auditoria quando realizar alterações críticas.

---

Se desejar, eu posso também:
- Gerar um `PDF` com este manual;
- Tornar o texto mais formal/institucional;
- Incluir capturas de tela e links diretos para telas do aplicativo.
