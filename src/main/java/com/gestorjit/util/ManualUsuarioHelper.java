package com.gestorjit.util;

import java.util.LinkedHashMap;
import java.util.Map;

public class ManualUsuarioHelper {

        public static Map<String, String> getTopicos() {
                Map<String, String> topicos = new LinkedHashMap<>();

                topicos.put("❓ Introdução e Suporte",
                                "<h1>Bem-vindo ao Ajuda - Gestor JIT</h1>" +
                                                "<p>Aqui você encontra o passo a passo para as principais funções do sistema.</p>"
                                                +
                                                "<h3>Dúvidas Comuns:</h3>" +
                                                "<ul>" +
                                                "<li><a href='#material'>Como cadastrar material?</a></li>" +
                                                "<li><a href='#ferramenta'>Como emprestar ferramenta?</a></li>" +
                                                "</ul>");

                topicos.put("📦 Como Cadastrar um Material?",
                                "<h1>Como Cadastrar um Material</h1>" +
                                                "<p>Siga os passos abaixo para adicionar um novo item ao catálogo:</p>"
                                                +
                                                "<ol>" +
                                                "<li>Acesse <b>Gestão de Estoque</b> no menu lateral.</li>" +
                                                "<li>Clique no botão <b>+ Novo Material</b> no topo da tela.</li>" +
                                                "<li>Preencha os campos obrigatórios:</li>" +
                                                "<ul>" +
                                                "<li><b>Código:</b> Identificador único (EAN ou interno).</li>" +
                                                "<li><b>Descrição:</b> Nome detalhado do produto.</li>" +
                                                "<li><b>Unidade:</b> Escolha (UN, CX, FARDO, etc).</li>" +
                                                "<li><b>Estoque Mínimo:</b> Quantidade para alerta de compra.</li>" +
                                                "</ul>" +
                                                "<li>Clique em <b>Salvar</b>.</li>" +
                                                "</ol>");

                topicos.put("📥 Como Registrar Entrada (Empenho/Suprimento)?",
                                "<h1>Registrar Entrada de Materiais</h1>" +
                                                "<p>Escolha o tipo de entrada correto:</p>" +
                                                "<h3>A. Entrada por Empenho (Quota)</h3>" +
                                                "<ul>" +
                                                "<li>Use para registrar o valor orçamentário disponível (Nota de Empenho).</li>"
                                                +
                                                "<li>Acesse <b>Registrar Entrada</b> > Selecione <b>Empenho</b>.</li>" +
                                                "<li>Isso aumenta o 'Saldo Empenho' mas <b>NÃO</b> o estoque físico.</li>"
                                                +
                                                "</ul>" +
                                                "<h3>B. Entrada por Suprimento (Estoque Físico)</h3>" +
                                                "<ul>" +
                                                "<li>Use quando o material chega fisicamente (Compra Direta/Doação).</li>"
                                                +
                                                "<li>Acesse <b>Registrar Entrada</b> > Selecione <b>Suprimento</b>.</li>"
                                                +
                                                "<li>Isso aumenta diretamente o 'Estoque Físico'.</li>" +
                                                "</ul>");

                topicos.put("💰 Como Liquidar Empenho (Receber Material)?",
                                "<h1>Liquidação de Empenho</h1>" +
                                                "<p>Fluxo para quando o fornecedor entrega itens de um empenho:</p>" +
                                                "<ol>" +
                                                "<li>Acesse <b>Liquidação de Empenho</b>.</li>" +
                                                "<li>Selecione o Material.</li>" +
                                                "<li>Informe a <b>Quantidade Recebida</b>.</li>" +
                                                "<li>Marque a opção <b>Entrada Física Imediata</b> se o material já está no almoxarifado.</li>"
                                                +
                                                "<li>Clique em <b>Confirmar Recebimento</b>.</li>" +
                                                "</ol>" +
                                                "<p><i>Nota: O sistema debitará do Saldo de Empenho e creditará no Estoque Físico automaticamente.</i></p>");

                topicos.put("📤 Como Registrar Saída / Requisição?",
                                "<h1>Registrar Saída</h1>" +
                                                "<p>Para retirar materiais do estoque para uso:</p>" +
                                                "<ol>" +
                                                "<li>Acesse <b>Saída / Requisição</b>.</li>" +
                                                "<li>Busque o material pelo nome ou código.</li>" +
                                                "<li>Informe a <b>Quantidade</b> a retirar.</li>" +
                                                "<li>(Opcional) Informe quem retirou.</li>" +
                                                "<li>Clique em <b>Registrar Saída</b>.</li>" +
                                                "</ol>" +
                                                "<p>O estoque físico será reduzido imediatamente.</p>");

                topicos.put("🔧 Como Gerenciar Ferramentas?",
                                "<h1>Empréstimo de Ferramentas</h1>" +
                                                "<h3>Retirada (Empréstimo):</h3>" +
                                                "<ol>" +
                                                "<li>Acesse <b>Ferramentas / BP</b>.</li>" +
                                                "<li>Selecione a ferramenta disponível na lista.</li>" +
                                                "<li>Clique em <b>Registrar Retirada</b>.</li>" +
                                                "<li>Escolha o Funcionário responsável.</li>" +
                                                "<li>Confirme. O status mudará para 'Em Uso'.</li>" +
                                                "</ol>" +
                                                "<h3>Devolução:</h3>" +
                                                "<ol>" +
                                                "<li>Selecione a ferramenta marcada como 'Em Uso'.</li>" +
                                                "<li>Clique em <b>Registrar Devolução</b>.</li>" +
                                                "<li>Confirme para liberar a ferramenta novamente.</li>" +
                                                "</ol>");

                topicos.put("📊 Como Emitir Relatórios?",
                                "<h1>Emissão de Relatórios</h1>" +
                                                "<p>Para exportar dados do sistema:</p>" +
                                                "<ol>" +
                                                "<li>Acesse <b>Relatórios</b> no menu.</li>" +
                                                "<li>Escolha o tipo de relatório (Estoque, Entradas, Saídas, etc).</li>"
                                                +
                                                "<li>Selecione o formato desejado (PDF ou Excel/CSV).</li>" +
                                                "<li>Clique em <b>Gerar</b> e escolha onde salvar o arquivo.</li>" +
                                                "</ol>");

                return topicos;
        }
}
