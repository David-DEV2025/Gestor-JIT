package com.gestorjit.util;

import java.util.LinkedHashMap;
import java.util.Map;

public class ManualUsuarioHelper {
    private static String getImgUrl(String path) {
        java.net.URL url = ManualUsuarioHelper.class.getResource("/" + path);
        if (url != null) return url.toExternalForm();
        return path;
    }

    private static String img(String path, String alt) {
        return "<p style='text-align:left; margin: 10px 0;'><img src='" + getImgUrl(path) + "' alt='" + alt + "' width='500' style='border:1px solid #ccc; display: block; margin-left: 0; margin-right: auto;'/></p>";
    }

    public static Map<String, String> getTopicos() {
        Map<String, String> topicos = new LinkedHashMap<>();

        topicos.put("❓ Introdução e Suporte",
                "<h2>Bem-vindo ao Ajuda - Gestor JIT</h2>" +
                        "<p>Aqui você encontra o passo a passo para as principais funções do sistema.</p>" +
                        img("images/manual/dashboard_geral.png", "Visão Geral") +
                        "<h3>Dúvidas Comuns:</h3>" +
                        "<ul>" +
                        "<li><a href='#comofacologinnosistema'>Como faço login no sistema?</a></li>" +
                        "<li><a href='#comorecuparminhasenha'>Como recupero minha senha?</a></li>" +
                        "<li><a href='#comocadastrarmaterial'>Como cadastrar material?</a></li>" +
                        "<li><a href='#comoemprestorferramenta'>Como emprestar ferramenta?</a></li>" +
                        "<li><a href='#limpezaeconservacaovisaogeral'>Limpeza e Conservação (Visão geral)</a></li>" +
                        "</ul>");

        topicos.put("🔐 Como faço login no sistema?",
                "<h2>Como faço login no sistema?</h2>" +
                        "<p>Abra o aplicativo, informe seu <b>Usuário</b> e <b>Senha</b> na tela de login e clique em <b>ACESSAR SISTEMA</b>.</p>" +
                        img("images/manual/login_screen.png", "Tela de Login") +
                        "<p>Mensagens de erro aparecem em vermelho; verifique as credenciais. Em caso de sucesso, a janela principal será exibida.</p>");

        topicos.put("✉️ Como recupero minha senha?",
                "<h2>Como recupero minha senha?</h2>" +
                        "<p>Na tela de login, clique em <b>Esqueci a senha</b> e siga as instruções (informe usuário ou e‑mail conforme solicitado).</p>" +
                        img("images/manual/recuperar_senha.png", "Recuperação de Senha") +
                        "<p>Siga o e‑mail ou as instruções exibidas para redefinir a senha.</p>");

        topicos.put("📦 Como cadastrar material?",
                "<h2>Como cadastrar um Material</h2>" +
                        "<p>Siga os passos abaixo para adicionar um novo item ao catálogo:</p>" +
                        "<ol>" +
                        "<li>Acesse <b>Estoque / Materiais</b> no menu lateral.</li>" +
                        "<li>Clique no botão <b>+ Novo Material</b> ou <b>Novo</b> na tela.</li>" +
                        "<li>Preencha os campos obrigatórios: <b>Código, Descrição, Unidade, Estoque Mínimo</b> e outros conforme necessário.</li>" +
                        "<li>Clique em <b>Salvar</b>.</li>" +
                        "</ol>" +
                        img("images/manual/cadastro_material.png", "Cadastro de Material"));

        topicos.put("📥 Como registrar entrada (Empenho/Suprimento)?",
                "<h2>Registrar Entrada de Materiais</h2>" +
                        "<p>Escolha o tipo de entrada correto:</p>" +
                        "<h3>A. Entrada por Empenho (Quota)</h3>" +
                        "<ul>" +
                        "<li>Use para registrar o valor orçamentário disponível (Nota de Empenho).</li>" +
                        "<li>Acesse <b>Registrar Entrada</b> e selecione <b>Empenho</b>.</li>" +
                        "<li>Isso aumenta o 'Saldo Empenho' mas <b>NÃO</b> o estoque físico.</li>" +
                        "</ul>" +
                        "<h3>B. Entrada por Suprimento (Estoque Físico)</h3>" +
                        "<ul>" +
                        "<li>Use quando o material chega fisicamente (Compra/Doação).</li>" +
                        "<li>Acesse <b>Registrar Entrada</b> e selecione <b>Suprimento</b>.</li>" +
                        "<li>Isso aumenta o 'Estoque Físico'.</li>" +
                        "</ul>" +
                        img("images/manual/registro_entrada.png", "Registro de Entrada"));

        topicos.put("📤 Como registrar saída (Requisição)?",
                "<h2>Registrar Saída</h2>" +
                        "<p>Para retirar materiais do estoque para uso:</p>" +
                        "<ol>" +
                        "<li>Acesse <b>Saída / Requisição</b>.</li>" +
                        "<li>Busque o material pelo nome ou código.</li>" +
                        "<li>Informe a <b>Quantidade</b> a retirar e (opcional) o usuário solicitante.</li>" +
                        "<li>Clique em <b>Registrar Saída</b>.</li>" +
                        "</ol>" +
                        "<p>O estoque físico será reduzido imediatamente e o registro ficará no histórico.</p>" +
                        img("images/manual/registro_saida.png", "Registro de Saída"));

        topicos.put("🔧 Como emprestar ferramenta?",
                "<h2>Empréstimo de Ferramentas</h2>" +
                        "<h3>Retirada (Empréstimo)</h3>" +
                        "<ol>" +
                        "<li>Acesse <b>Ferramentas / BP</b>.</li>" +
                        "<li>Selecione a ferramenta disponível na lista.</li>" +
                        "<li>Clique em <b>Registrar Retirada</b>.</li>" +
                        "<li>Escolha o funcionário responsável e informe data/prazo.</li>" +
                        "<li>Confirme. O status mudará para 'Em Uso'.</li>" +
                        "</ol>" +
                        "<h3>Devolução</h3>" +
                        "<ol>" +
                        "<li>Localize o item marcado como 'Em Uso'.</li>" +
                        "<li>Clique em <b>Registrar Devolução</b> e confirme a condição.</li>" +
                        "</ol>" +
                        img("images/manual/emprestimo_ferramenta.png", "Empréstimo de Ferramentas"));

        topicos.put("💰 Como liquidar empenho?",
                "<h2>Liquidação de Empenho</h2>" +
                        "<ol>" +
                        "<li>Acesse <b>Liquidação de Empenho</b>.</li>" +
                        "<li>Selecione o empenho ou material relacionado.</li>" +
                        "<li>Informe a quantidade recebida e confirme se será entrada física.</li>" +
                        "<li>Clique em <b>Confirmar Recebimento</b>.</li>" +
                        "</ol>" +
                        "<p>O sistema ajustará saldo de empenho e estoque físico conforme configuração.</p>" +
                        img("images/manual/liquidacao_empenho.png", "Liquidação de Empenho"));

        topicos.put("📊 Como emitir relatórios e exportar?",
                "<h2>Emissão de Relatórios</h2>" +
                        "<ol>" +
                        "<li>Acesse <b>Relatórios</b>.</li>" +
                        "<li>Escolha o tipo de relatório (Estoque, Entradas, Saídas, Ferramentas, Desperdício, Funcionários, Pedido de Compra, etc.).</li>" +
                        "<li>Escolha o formato (PDF ou Excel/XLSX). Para cada PDF, há uma opção XLSX correspondente.</li>" +
                        "<li>Clique em <b>Gerar</b> e salve o arquivo no local desejado.</li>" +
                        "</ol>" +
                        "<p>Por padrão, o caminho do arquivo gerado é exibido na tela.</p>" +
                        img("images/manual/tela_relatorios.png", "Tela de Relatórios"));
        
        topicos.put("📝 Bloco de Notas e Calculadora",
                "<h2>Utilitários</h2>" +
                        "<h3>Bloco de Notas</h3>" +
                        "<p>Use para lembretes rápidos. Você pode marcar um lembrete como <b>concluído</b> para parar os alertas.</p>" +
                        "<h3>Calculadora</h3>" +
                        "<p>Realize cálculos rápidos sem sair do sistema. Possui histórico de operações para conferência.</p>");

        topicos.put("🧽 Limpeza e Conservação (Visão geral)",
                "<h2>Limpeza e Conservação</h2>" +
                        "<p>O módulo <b>Limpeza e Conservação</b> permite cadastrar ambientes e tarefas, montar escalas, registrar execuções com consumo de materiais (integrado ao estoque) e gerar relatórios em CSV.</p>" +
                        "<ol>" +
                        "<li>Acesse <b>🧽 Limpeza e Conservação</b> no menu lateral.</li>" +
                        "<li>Use as abas: <b>Ambientes</b>, <b>Tarefas</b>, <b>Escala</b>, <b>Execução e Consumo</b> e <b>Relatórios</b>.</li>" +
                        "</ol>" +
                        img("images/manual/limpeza_visao_geral.png", "Limpeza e Conservação - Visão geral (ilustração)"));

        topicos.put("🧽 Limpeza — Como cadastrar ambientes?",
                "<h2>Limpeza — Cadastro de Ambientes</h2>" +
                        "<ol>" +
                        "<li>Abra a aba <b>Ambientes</b>.</li>" +
                        "<li>Preencha <b>Código</b>, <b>Descrição</b> e (opcional) <b>Setor</b>.</li>" +
                        "<li>Marque <b>Ativo</b> conforme necessário.</li>" +
                        "<li>Clique em <b>Salvar</b>. O ambiente aparecerá na lista.</li>" +
                        "</ol>" +
                        img("images/manual/limpeza_ambientes.png", "Limpeza - Cadastro de ambientes (ilustração)"));

        topicos.put("🧽 Limpeza — Como cadastrar tarefas?",
                "<h2>Limpeza — Cadastro de Tarefas</h2>" +
                        "<ol>" +
                        "<li>Abra a aba <b>Tarefas</b>.</li>" +
                        "<li>Selecione um <b>Ambiente</b>.</li>" +
                        "<li>Informe o <b>Tipo</b> (ex.: limpeza, conservação, reposição).</li>" +
                        "<li>Defina a <b>Frequência diária</b> e (opcional) o <b>Tempo estimado</b>.</li>" +
                        "<li>Clique em <b>Salvar</b>.</li>" +
                        "</ol>" +
                        img("images/manual/limpeza_tarefas.png", "Limpeza - Cadastro de tarefas (ilustração)"));

        topicos.put("🧽 Limpeza — Como criar escala e alocar servidores?",
                "<h2>Limpeza — Escalas e Alocação</h2>" +
                        "<h3>Criar uma nova escala</h3>" +
                        "<ol>" +
                        "<li>Abra a aba <b>Escala</b>.</li>" +
                        "<li>Informe <b>Data início</b> e (opcional) <b>Data fim</b>.</li>" +
                        "<li>Clique em <b>Criar Escala</b>.</li>" +
                        "</ol>" +
                        img("images/manual/limpeza_escala_criar.png", "Limpeza - Criar escala (ilustração)") +
                        "<h3>Adicionar itens na escala</h3>" +
                        "<ol>" +
                        "<li>Selecione a escala.</li>" +
                        "<li>Selecione a <b>Tarefa</b>, o <b>Servidor responsável</b> e (opcional) o <b>Substituto</b>.</li>" +
                        "<li>Defina o período do vínculo.</li>" +
                        "<li>Clique em <b>Adicionar Item</b>.</li>" +
                        "</ol>" +
                        img("images/manual/limpeza_escala_itens.png", "Limpeza - Itens da escala (ilustração)") +
                        "<h3>Desativar item</h3>" +
                        "<p>Selecione um item na lista e clique em <b>Desativar Selecionado</b>. A ação é registrada para auditoria.</p>" +
                        img("images/manual/limpeza_escala_desativar.png", "Limpeza - Desativar item da escala (ilustração)"));

        topicos.put("🧽 Limpeza — Como registrar execução e consumo?",
                "<h2>Limpeza — Execução e Consumo de Materiais</h2>" +
                        "<p>Ao registrar a execução, o sistema lança automaticamente uma saída no estoque e registra o consumo vinculado à execução.</p>" +
                        "<ol>" +
                        "<li>Abra a aba <b>Execução e Consumo</b>.</li>" +
                        "<li>Selecione a <b>Tarefa executada</b> e o <b>Servidor executor</b>.</li>" +
                        "<li>Selecione o <b>Material consumido</b> e informe a <b>Quantidade (unidades)</b>.</li>" +
                        "<li>(Opcional) Informe <b>Observação</b> e <b>Divergência previsto x realizado</b>.</li>" +
                        "<li>Clique em <b>Registrar Execução</b>.</li>" +
                        "</ol>" +
                        img("images/manual/limpeza_execucao_registrar.png", "Limpeza - Registrar execução e consumo (ilustração)"));

        topicos.put("🧽 Limpeza — Como estornar uma execução?",
                "<h2>Limpeza — Estorno de Execução</h2>" +
                        "<p>O estorno remove o consumo e a execução e também estorna a saída lançada no estoque.</p>" +
                        "<ol>" +
                        "<li>Abra a aba <b>Execução e Consumo</b>.</li>" +
                        "<li>Em <b>Execuções recentes</b>, selecione a execução.</li>" +
                        "<li>Clique em <b>Estornar Selecionada</b> e confirme.</li>" +
                        "</ol>" +
                        img("images/manual/limpeza_execucao_estornar.png", "Limpeza - Estornar execução (ilustração)"));

        topicos.put("🧽 Limpeza — Como exportar relatórios (CSV)?",
                "<h2>Limpeza — Relatórios (CSV)</h2>" +
                        "<p>Na aba <b>Relatórios</b>, use os filtros de período e (opcionalmente) de servidor/ambiente para exportar os dados.</p>" +
                        "<h3>Consumo de materiais</h3>" +
                        "<ol>" +
                        "<li>Defina <b>Início</b> e <b>Fim</b>.</li>" +
                        "<li>(Opcional) Selecione <b>Servidor</b> e/ou <b>Ambiente</b>.</li>" +
                        "<li>Clique em <b>Exportar CSV - Consumo</b>.</li>" +
                        "</ol>" +
                        img("images/manual/limpeza_relatorio_consumo_csv.png", "Limpeza - Exportar CSV de consumo (ilustração)") +
                        "<h3>Execuções vs planejadas</h3>" +
                        "<ol>" +
                        "<li>Defina <b>Início</b> e <b>Fim</b>.</li>" +
                        "<li>(Opcional) Selecione <b>Ambiente</b>.</li>" +
                        "<li>Clique em <b>Exportar CSV - Execuções vs Planejadas</b>.</li>" +
                        "</ol>" +
                        img("images/manual/limpeza_relatorio_execucoes_csv.png", "Limpeza - Exportar CSV de execuções vs planejadas (ilustração)"));

        topicos.put("🗂️ Histórico e Auditoria",
                "<h2>Histórico de Entradas e Saídas</h2>" +
                        "<p>Use filtros por material e intervalo de datas em <b>Estoque</b> ou em <b>Relatórios</b> para consultar o histórico. Para auditoria, verifique logs e registros de usuário nas operações.</p>" +
                        img("images/manual/historico_estoque.png", "Histórico de Estoque"));

        topicos.put("🔄 Atualizações do Sistema",
                "<h2>Como atualizar o Gestor JIT</h2>" +
                        "<p>Acesse o módulo <b>Atualizações</b> na barra lateral.</p>" +
                        "<p>Selecione o arquivo de atualização fornecido (.jar ou pacote) e siga as instruções na tela para aplicar melhorias e correções.</p>");

        topicos.put("⚠️ Como lidar com falhas e erros",
                "<h2>O que fazer quando uma ação falha</h2>" +
                        "<ul>" +
                        "<li>Verifique a mensagem de erro exibida na tela.</li>" +
                        "<li>Consulte logs em <b>build/reports/problems/</b> ou nos arquivos `error_log*.txt`.</li>" +
                        "<li>Registre passos para reproduzir e envie para suporte.</li>" +
                        "</ul>");

        topicos.put("💾 Backup e Restauração",
                "<h2>Backup e Restauração do Banco</h2>" +
                        "<p>O banco é um arquivo SQLite chamado <b>gestorjit.db</b> armazenado na pasta de dados do usuário.</p>" +
                        "<p>No Windows, o caminho padrão é <b>%APPDATA%\\GestorJIT\\gestorjit.db</b> (fallback: pasta do seu usuário).</p>" +
                        "<ol>" +
                        "<li>Para backup: pare o aplicativo e copie o arquivo `gestor_jit.db` para local seguro.</li>" +
                        "<li>Para restaurar: substitua o arquivo e reinicie o aplicativo.</li>" +
                        "</ol>" +
                        img("images/manual/tela_backup.png", "Tela de Backup"));

        topicos.put("🧾 Logs e Diagnóstico",
                "<h2>Gerar e interpretar logs</h2>" +
                        "<p>Logs aparecem no console e em arquivos sob <b>build/reports/problems/</b>. Verifique stack traces e timestamps para localizar erros.</p>");

        topicos.put("🔌 Driver JDBC e erro de conexão",
                "<h2>Erro: No suitable driver found for jdbc:sqlite</h2>" +
                        "<p>Certifique-se de que o JAR do driver <b>sqlite-jdbc</b> esteja presente em <b>lib/</b> e incluído no classpath da execução.</p>");

        topicos.put("📤 Exportar dados para outros sistemas",
                "<h2>Exportar Dados</h2>" +
                        "<p>Use a exportação para Excel/XLSX disponível em Relatórios para transferir dados entre sistemas.</p>");

        topicos.put("📣 Solicitar suporte ou sugerir melhorias",
                "<h2>Solicitar Suporte</h2>" +
                        "<p>Reúna: versão do app, passos para reproduzir, logs e prints. Envie para o suporte interno ou abra um issue no repositório do projeto.</p>");

        topicos.put("✅ Boas práticas",
                "<h2>Boas práticas</h2>" +
                        "<ul>" +
                        "<li>Faça backup antes de operações em lote.</li>" +
                        "<li>Teste mudanças em ambiente de homologação.</li>" +
                        "<li>Mantenha registros de auditoria e backups regulares.</li>" +
                        "</ul>");

        return topicos;
    }
}
