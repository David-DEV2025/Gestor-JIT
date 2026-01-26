package com.gestorjit.util;

import com.gestorjit.dao.BaixaFerramentaDAO;
import com.gestorjit.dao.EmpresaDAO;
import com.gestorjit.dao.EntradaDAO;
import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.dao.RequisicaoFerramentaDAO;
import com.gestorjit.dao.SaidaDAO;
import com.gestorjit.dao.SaidaDesperdicioDAO;
import com.gestorjit.dao.FuncionarioDAO;
import com.gestorjit.model.BaixaFerramenta;
import com.gestorjit.model.Empresa;
import com.gestorjit.model.Entrada;
import com.gestorjit.model.Material;
import com.gestorjit.model.RequisicaoFerramenta;
import com.gestorjit.model.Saida;
import com.gestorjit.model.SaidaDesperdicio;
import com.gestorjit.model.Ferramenta;
import com.gestorjit.model.Funcionario;
import com.gestorjit.model.PedidoCompra;
import com.gestorjit.model.ItemPedidoCompra;
import com.gestorjit.model.PedidoLiquidacao;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Image;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.HeaderFooter;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.awt.Color;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Locale;

public class ReportGenerators {

    private static Document abrirDocumentoComCabecalho(PdfWriter[] outWriter, String caminho, String titulo) throws IOException, DocumentException {
        FileOutputStream fos = new FileOutputStream(caminho);
        Document document = new Document();
        PdfWriter writer = PdfWriter.getInstance(document, fos);
        outWriter[0] = writer;
        HeaderFooter footer = new HeaderFooter(new Phrase("Página "), true);
        document.setFooter(footer);
        document.open();
        document.setMargins(28f,28f,28f,28f);
        try (InputStream is = ReportGenerators.class.getResourceAsStream("/images/logo.JIT.png")) {
            if (is != null) {
                byte[] bytes = is.readAllBytes();
                Image img = Image.getInstance(bytes);
                img.scaleToFit(100, 100);
                img.setAlignment(Image.ALIGN_CENTER);
                document.add(img);
            }
        } catch (Exception ignored) {}
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15);
        Paragraph p = new Paragraph(titulo, titleFont);
        p.setAlignment(Element.ALIGN_CENTER);
        document.add(p);
        document.add(new Paragraph(" "));
        return document;
    }

    private static PdfPCell headerCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));
        cell.setBackgroundColor(new Color(208,208,208));
        return cell;
    }

    private static final NumberFormat NF = NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR"));
    static {
        NF.setMinimumFractionDigits(0);
        NF.setMaximumFractionDigits(2);
    }

    // ===================== RELATÓRIOS PDF =====================

    public static void gerarRelatorioBaixasFerramentasFiltrado(String caminho, List<BaixaFerramenta> lista) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(caminho));
            document.open();

            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph pTitle = new Paragraph("Relatório de Baixas de Ferramentas", fontTitle);
            pTitle.setAlignment(Element.ALIGN_CENTER);
            document.add(pTitle);
            document.add(new Paragraph("Gerado em: " + java.time.LocalDateTime.now()));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.addCell(headerCell("Data"));
            table.addCell(headerCell("Qtd"));
            table.addCell(headerCell("Motivo"));
            table.addCell(headerCell("Observação"));

            for (BaixaFerramenta b : lista) {
                table.addCell(b.getDataBaixa().toString());
                table.addCell(String.valueOf(b.getQuantidade()));
                table.addCell(b.getMotivo());
                table.addCell(b.getObservacao() != null ? b.getObservacao() : "");
            }
            document.add(table);
            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void gerarRelatorioEstoquePDF(String caminho) throws IOException, DocumentException {
        MaterialDAO dao = new MaterialDAO();
        List<Material> lista = dao.listarTodos();

        PdfWriter[] out = new PdfWriter[1];
        Document document = abrirDocumentoComCabecalho(out, caminho, "Relatório de Estoque Atualizado - Gestor JIT");

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        String[] headers = { "Código", "Descrição", "Unid.", "Físico Total", "Saldo Empenho", "Ent. Suprimento" };
        for (String h : headers) table.addCell(headerCell(h));

        for (Material m : lista) {
            table.addCell(m.getCodigo());
            table.addCell(m.getDescricao());
            table.addCell(m.getUnidade());
            table.addCell(NF.format(m.getEstoqueFisicoTotal()));
            table.addCell(NF.format(m.getSaldoEmpenho()));
            table.addCell(NF.format(m.getSaldoSuprimento()));
        }

        document.add(table);
        document.close();
    }

    public static void gerarRelatorioEstoqueMinimoPDF(String caminho) throws IOException, DocumentException {
        MaterialDAO dao = new MaterialDAO();
        List<Material> lista = dao.listarTodos();

        PdfWriter[] out = new PdfWriter[1];
        Document document = abrirDocumentoComCabecalho(out, caminho, "Relatório de Estoque Baixo (Abaixo do Mínimo)");

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.addCell(headerCell("Código"));
        table.addCell(headerCell("Descrição"));
        table.addCell(headerCell("Unid."));
        table.addCell(headerCell("Mínimo"));
        table.addCell(headerCell("Atual"));

        for (Material m : lista) {
            if (m.isAbaixoDoMinimo()) {
                table.addCell(m.getCodigo());
                table.addCell(m.getDescricao());
                table.addCell(m.getUnidade());
                table.addCell(NF.format(m.getEstoqueMinimo()));
                table.addCell(NF.format(m.getEstoqueFisicoTotal()));
            }
        }
        document.add(table);
        document.close();
    }

    public static void gerarRelatorioFerramentasEmUsoPDF(String caminho) throws IOException, DocumentException {
        RequisicaoFerramentaDAO dao = new RequisicaoFerramentaDAO();
        List<RequisicaoFerramenta> lista = dao.listarEmUso();

        PdfWriter[] out = new PdfWriter[1];
        Document document = abrirDocumentoComCabecalho(out, caminho, "Relatório de Ferramentas em Uso (Empréstimos)");

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.addCell(headerCell("Data Retirada"));
        table.addCell(headerCell("Ferramenta"));
        table.addCell(headerCell("Funcionário"));
        table.addCell(headerCell("Qtd"));

        for (RequisicaoFerramenta r : lista) {
            table.addCell(r.getDataRetirada().toString());
            table.addCell(r.getFerramentaNome());
            table.addCell(r.getFuncionarioNome());
            table.addCell("1");
        }
        document.add(table);
        document.close();
    }

    public static void gerarRelatorioDesperdicioPDF(String caminho) throws IOException, DocumentException {
        SaidaDesperdicioDAO dao = new SaidaDesperdicioDAO();
        List<SaidaDesperdicio> lista = dao.listarTodas();

        PdfWriter[] out = new PdfWriter[1];
        Document document = abrirDocumentoComCabecalho(out, caminho, "Relatório de Baixas por Desperdício");

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.addCell(headerCell("Data"));
        table.addCell(headerCell("Material/Ferramenta"));
        table.addCell(headerCell("Qtd"));
        table.addCell(headerCell("Motivo"));
        table.addCell(headerCell("Obs"));

        for (SaidaDesperdicio s : lista) {
            table.addCell(s.getDataSaida().toString());
            table.addCell(s.getMaterialNome());
            table.addCell(NF.format(s.getQuantidade()));
            table.addCell(s.getMotivo());
            table.addCell(s.getJustificativa());
        }
        document.add(table);
        document.close();
    }

    public static void gerarDeclaracaoMalUsoFerramentaPDF(Ferramenta ferramenta, int funcionarioId, int quantidade, String observacao) {
        try {
            FuncionarioDAO fdao = new FuncionarioDAO();
            Funcionario func = fdao.buscarPorId(funcionarioId);
            String base = System.getenv("LOCALAPPDATA");
            if (base == null || base.isEmpty()) base = System.getProperty("user.home");
            String caminho = base + "\\GestorJIT\\logs\\declaracao_mal_uso_" + System.currentTimeMillis() + ".pdf";
            try (FileOutputStream fos = new FileOutputStream(caminho)) {
                Document document = new Document();
                PdfWriter.getInstance(document, fos);
                HeaderFooter footer = new HeaderFooter(new Phrase("Página "), true);
                document.setFooter(footer);
                document.open();
                document.setMargins(28f,28f,28f,28f);
                try (InputStream is = ReportGenerators.class.getResourceAsStream("/images/logo.JIT.png")) {
                    if (is != null) {
                        byte[] bytes = is.readAllBytes();
                        Image img = Image.getInstance(bytes);
                        img.scaleToFit(100, 100);
                        img.setAlignment(Image.ALIGN_CENTER);
                        document.add(img);
                    }
                } catch (Exception ignored) {}
                Paragraph title = new Paragraph("Gestor JIT - Declaração de Ciência de Desconto",
                        FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15));
                title.setAlignment(Element.ALIGN_CENTER);
                document.add(title);
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Responsável: " + (func != null ? func.getNome() : "N/D")));
                document.add(new Paragraph("Ferramenta: " + ferramenta.getDescricao() + " (Qtd: " + quantidade + ")"));
                document.add(new Paragraph("Motivo: MAL USO"));
                if (observacao != null && !observacao.isEmpty())
                    document.add(new Paragraph("Observações: " + observacao));
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Declaro estar ciente do desconto correspondente decorrente de desperdício por mal uso, conforme termo de responsabilidade."));
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Assinatura: ____________________________"));
                document.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void gerarRelatorioFuncionariosAtivos(String caminho) throws IOException, DocumentException {
        gerarRelatorioFuncionariosFiltrado(caminho, "Relatório de Funcionários Ativos", f -> f.isAtivo());
    }

    public static void gerarRelatorioFuncionariosInativos(String caminho) throws IOException, DocumentException {
        gerarRelatorioFuncionariosFiltrado(caminho, "Relatório de Funcionários Inativos", f -> !f.isAtivo());
    }

    public static void gerarRelatorioFuncionariosAtivosTerceirizados(String caminho) throws IOException, DocumentException {
        gerarRelatorioFuncionariosFiltrado(caminho, "Relatório de Funcionários Ativos Terceirizados", f -> f.isAtivo() && f.isTerceirizado());
    }

    public static void gerarRelatorioFuncionariosAtivosServidores(String caminho) throws IOException, DocumentException {
        gerarRelatorioFuncionariosFiltrado(caminho, "Relatório de Funcionários Ativos Servidores", f -> f.isAtivo() && !f.isTerceirizado());
    }

    private static void gerarRelatorioFuncionariosFiltrado(String caminho, String titulo, java.util.function.Predicate<Funcionario> filtro) throws IOException, DocumentException {
        FuncionarioDAO dao = new FuncionarioDAO();
        List<Funcionario> lista = dao.listarTodos();

        PdfWriter[] out = new PdfWriter[1];
        Document document = abrirDocumentoComCabecalho(out, caminho, titulo);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.addCell(headerCell("Nome"));
        table.addCell(headerCell("Matrícula"));
        table.addCell(headerCell("Função"));
        table.addCell(headerCell("Vínculo"));

        for (Funcionario f : lista) {
            if (filtro.test(f)) {
                table.addCell(f.getNome());
                table.addCell(f.getMatricula() != null ? f.getMatricula() : "-");
                table.addCell(f.getFuncao() != null ? f.getFuncao() : "-");
                table.addCell(f.isTerceirizado() ? "Terceirizado" : "Servidor");
            }
        }
        document.add(table);
        document.close();
    }



    public static void gerarRelatorioEmpresasPDF(String caminho, String filtro) throws IOException, DocumentException {
        EmpresaDAO dao = new EmpresaDAO();
        List<Empresa> lista = dao.listarTodas();

        PdfWriter[] out = new PdfWriter[1];
        Document document = abrirDocumentoComCabecalho(out, caminho, "Relatório de Empresas Cadastradas");

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.addCell(headerCell("CNPJ"));
        table.addCell(headerCell("Razão Social"));
        table.addCell(headerCell("Nome Fantasia"));
        table.addCell(headerCell("Contato"));

        for (Empresa e : lista) {
            table.addCell(e.getCnpj());
            table.addCell(e.getRazaoSocial());
            table.addCell(e.getNomeFantasia());
            table.addCell(e.getTelefone() + " / " + e.getEmail());
        }
        document.add(table);
        document.close();
    }

    public static void gerarRelatorioSaidasPDF(String caminho) throws IOException, DocumentException {
        SaidaDAO dao = new SaidaDAO();
        List<Saida> lista = dao.listarTodas();

        PdfWriter[] out = new PdfWriter[1];
        Document document = abrirDocumentoComCabecalho(out, caminho, "Relatório de Saídas (Requisições)");

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.addCell(headerCell("Data"));
        table.addCell(headerCell("Material"));
        table.addCell(headerCell("Qtd"));
        table.addCell(headerCell("Solicitante"));
        table.addCell(headerCell("Destino"));

        for (Saida s : lista) {
            table.addCell(s.getDataSaida().toString());
            table.addCell(s.getMaterialNome());
            table.addCell(NF.format(s.getQuantidade()));
            table.addCell(s.getSolicitanteNome());
            table.addCell(s.getDestino());
        }
        document.add(table);
        document.close();
    }

    public static void gerarRelatorioEntradasPDF(String caminho, String filtroTipo) throws IOException, DocumentException {
        EntradaDAO dao = new EntradaDAO();
        List<Entrada> lista = dao.listarTodas();

        PdfWriter[] out = new PdfWriter[1];
        Document document = abrirDocumentoComCabecalho(out, caminho, "Relatório de Entradas");

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.addCell(headerCell("Data"));
        table.addCell(headerCell("Tipo"));
        table.addCell(headerCell("Material"));
        table.addCell(headerCell("Qtd"));
        table.addCell(headerCell("Valor Total"));

        for (Entrada e : lista) {
            if (filtroTipo == null || e.getTipo().equalsIgnoreCase(filtroTipo)) {
                table.addCell(e.getDataEntrada().toString());
                table.addCell(e.getTipo());
                table.addCell(e.getMaterialNome());
                table.addCell(NF.format(e.getQuantidade()));
                table.addCell(NF.format(e.getValorTotal()));
            }
        }
        document.add(table);
        document.close();
    }

    // ===================== EXPORTAÇÃO EXCEL (XLSX) =====================

    private static void criarCabecalhoExcel(Sheet sheet, String[] headers) {
        Row headerRow = sheet.createRow(0);
        CellStyle style = sheet.getWorkbook().createCellStyle();
        org.apache.poi.ss.usermodel.Font font = sheet.getWorkbook().createFont();
        font.setBold(true);
        style.setFont(font);
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }

    private static void salvarExcel(Workbook workbook, String caminho) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            workbook.write(fos);
        }
        workbook.close();
    }

    public static void gerarRelatorioEstoqueExcel(String caminho) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Estoque");
            criarCabecalhoExcel(sheet, new String[]{"Código", "Descrição", "Unidade", "Estoque Físico", "Saldo Empenho", "Saldo Suprimento"});
            
            MaterialDAO dao = new MaterialDAO();
            List<Material> lista = dao.listarTodos();
            int rowNum = 1;
            for (Material m : lista) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(m.getCodigo());
                row.createCell(1).setCellValue(m.getDescricao());
                row.createCell(2).setCellValue(m.getUnidade());
                row.createCell(3).setCellValue(m.getEstoqueFisicoTotal());
                row.createCell(4).setCellValue(m.getSaldoEmpenho());
                row.createCell(5).setCellValue(m.getSaldoSuprimento());
            }
            salvarExcel(workbook, caminho);
        }
    }

    public static void gerarRelatorioEstoqueMinimoExcel(String caminho) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Estoque Mínimo");
            criarCabecalhoExcel(sheet, new String[]{"Código", "Descrição", "Unidade", "Mínimo", "Atual"});
            
            MaterialDAO dao = new MaterialDAO();
            List<Material> lista = dao.listarTodos();
            int rowNum = 1;
            for (Material m : lista) {
                if (m.isAbaixoDoMinimo()) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(m.getCodigo());
                    row.createCell(1).setCellValue(m.getDescricao());
                    row.createCell(2).setCellValue(m.getUnidade());
                    row.createCell(3).setCellValue(m.getEstoqueMinimo());
                    row.createCell(4).setCellValue(m.getEstoqueFisicoTotal());
                }
            }
            salvarExcel(workbook, caminho);
        }
    }

    public static void gerarRelatorioPedidoCompraEstoqueMinimoExcel(String caminho) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Pedido Compra");
            criarCabecalhoExcel(sheet, new String[]{"Código", "Descrição", "Mínimo", "Atual", "Sugestão Compra"});
            
            MaterialDAO dao = new MaterialDAO();
            List<Material> lista = dao.listarTodos();
            int rowNum = 1;
            for (Material m : lista) {
                if (m.isAbaixoDoMinimo()) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(m.getCodigo());
                    row.createCell(1).setCellValue(m.getDescricao());
                    row.createCell(2).setCellValue(m.getUnidade());
                    row.createCell(3).setCellValue(m.getEstoqueMinimo());
                    row.createCell(4).setCellValue(m.getEstoqueFisicoTotal());
                    double sugestao = m.getEstoqueMinimo() * 2 - m.getEstoqueFisicoTotal();
                    row.createCell(4).setCellValue(sugestao > 0 ? sugestao : 0);
                }
            }
            salvarExcel(workbook, caminho);
        }
    }

    public static void gerarRelatorioEntradasExcel(String caminho, String filtroTipo) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Entradas");
            criarCabecalhoExcel(sheet, new String[]{"Data", "Tipo", "Material", "Quantidade", "Valor Total"});
            
            EntradaDAO dao = new EntradaDAO();
            List<Entrada> lista = dao.listarTodas();
            int rowNum = 1;
            for (Entrada e : lista) {
                if (filtroTipo == null || e.getTipo().equalsIgnoreCase(filtroTipo)) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(e.getDataEntrada().toString());
                    row.createCell(1).setCellValue(e.getTipo());
                    row.createCell(2).setCellValue(e.getMaterialNome());
                    row.createCell(3).setCellValue(e.getQuantidade());
                    row.createCell(4).setCellValue(e.getValorTotal());
                }
            }
            salvarExcel(workbook, caminho);
        }
    }

    public static void gerarRelatorioSaidasExcel(String caminho) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Saídas");
            criarCabecalhoExcel(sheet, new String[]{"Data", "Material", "Quantidade", "Solicitante", "Destino"});
            
            SaidaDAO dao = new SaidaDAO();
            List<Saida> lista = dao.listarTodas();
            int rowNum = 1;
            for (Saida s : lista) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(s.getDataSaida().toString());
                row.createCell(1).setCellValue(s.getMaterialNome());
                row.createCell(2).setCellValue(s.getQuantidade());
                row.createCell(3).setCellValue(s.getSolicitanteNome());
                row.createCell(4).setCellValue(s.getDestino());
            }
            salvarExcel(workbook, caminho);
        }
    }

    public static void gerarRelatorioFerramentasExcel(String caminho) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Ferramentas em Uso");
            criarCabecalhoExcel(sheet, new String[]{"Data Retirada", "Ferramenta", "Funcionário", "Quantidade"});
            
            RequisicaoFerramentaDAO dao = new RequisicaoFerramentaDAO();
            List<RequisicaoFerramenta> lista = dao.listarEmUso();
            int rowNum = 1;
            for (RequisicaoFerramenta r : lista) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(r.getDataRetirada().toString());
                row.createCell(1).setCellValue(r.getFerramentaNome());
                row.createCell(2).setCellValue(r.getFuncionarioNome());
                row.createCell(3).setCellValue(1);
            }
            salvarExcel(workbook, caminho);
        }
    }

    public static void gerarRelatorioDesperdicioExcel(String caminho) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Desperdício");
            criarCabecalhoExcel(sheet, new String[]{"Data", "Material/Ferramenta", "Quantidade", "Motivo", "Observação"});
            
            SaidaDesperdicioDAO dao = new SaidaDesperdicioDAO();
            List<SaidaDesperdicio> lista = dao.listarTodas();
            int rowNum = 1;
            for (SaidaDesperdicio s : lista) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(s.getDataSaida().toString());
                row.createCell(1).setCellValue(s.getMaterialNome());
                row.createCell(2).setCellValue(s.getQuantidade());
                row.createCell(3).setCellValue(s.getMotivo());
                row.createCell(4).setCellValue(s.getJustificativa());
            }
            salvarExcel(workbook, caminho);
        }
    }

    public static void gerarRelatorioEmpresasExcel(String caminho, String filtro) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Empresas");
            criarCabecalhoExcel(sheet, new String[]{"CNPJ", "Razão Social", "Nome Fantasia", "Contato"});
            
            EmpresaDAO dao = new EmpresaDAO();
            List<Empresa> lista = dao.listarTodas();
            int rowNum = 1;
            for (Empresa e : lista) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(e.getCnpj());
                row.createCell(1).setCellValue(e.getRazaoSocial());
                row.createCell(2).setCellValue(e.getNomeFantasia());
                row.createCell(3).setCellValue(e.getTelefone() + " / " + e.getEmail());
            }
            salvarExcel(workbook, caminho);
        }
    }

    public static void gerarRelatorioFuncionariosAtivosExcel(String caminho) throws IOException {
        gerarRelatorioFuncionariosFiltradoExcel(caminho, "Funcionários Ativos", f -> f.isAtivo());
    }

    public static void gerarRelatorioFuncionariosInativosExcel(String caminho) throws IOException {
        gerarRelatorioFuncionariosFiltradoExcel(caminho, "Funcionários Inativos", f -> !f.isAtivo());
    }

    public static void gerarRelatorioFuncionariosAtivosTerceirizadosExcel(String caminho) throws IOException {
        gerarRelatorioFuncionariosFiltradoExcel(caminho, "Terceirizados Ativos", f -> f.isAtivo() && f.isTerceirizado());
    }

    public static void gerarRelatorioFuncionariosAtivosServidoresExcel(String caminho) throws IOException {
        gerarRelatorioFuncionariosFiltradoExcel(caminho, "Servidores Ativos", f -> f.isAtivo() && !f.isTerceirizado());
    }

    private static void gerarRelatorioFuncionariosFiltradoExcel(String caminho, String sheetName, java.util.function.Predicate<Funcionario> filtro) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);
            criarCabecalhoExcel(sheet, new String[]{"Nome", "Matrícula", "Função", "Vínculo"});
            
            FuncionarioDAO dao = new FuncionarioDAO();
            List<Funcionario> lista = dao.listarTodos();
            int rowNum = 1;
            for (Funcionario f : lista) {
                if (filtro.test(f)) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue(f.getNome());
                    row.createCell(1).setCellValue(f.getMatricula() != null ? f.getMatricula() : "-");
                    row.createCell(2).setCellValue(f.getFuncao() != null ? f.getFuncao() : "-");
                    row.createCell(3).setCellValue(f.isTerceirizado() ? "Terceirizado" : "Servidor");
                }
            }
            salvarExcel(workbook, caminho);
        }
    }





    public static void gerarRelatorioPedidoCompraEstoqueMinimo(String caminho) throws IOException, DocumentException {
        MaterialDAO dao = new MaterialDAO();
        List<Material> lista = dao.listarTodos();

        PdfWriter[] out = new PdfWriter[1];
        Document document = abrirDocumentoComCabecalho(out, caminho, "Pedido de Compra - Estoque Mínimo");

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.addCell(headerCell("Código"));
        table.addCell(headerCell("Descrição"));
        table.addCell(headerCell("Mínimo"));
        table.addCell(headerCell("Atual"));
        table.addCell(headerCell("Sugestão Compra"));

        for (Material m : lista) {
            if (m.isAbaixoDoMinimo()) {
                table.addCell(m.getCodigo());
                table.addCell(m.getDescricao());
                table.addCell(NF.format(m.getEstoqueMinimo()));
                table.addCell(NF.format(m.getEstoqueFisicoTotal()));
                double sugestao = m.getEstoqueMinimo() * 2 - m.getEstoqueFisicoTotal();
                table.addCell(NF.format(Math.max(sugestao, 0)));
            }
        }
        document.add(table);
        document.close();
    }

    public static void gerarRelatorioBaixasFerramentasPDF(String caminho) throws IOException, DocumentException {
        List<BaixaFerramenta> lista = new BaixaFerramentaDAO().listarTodas();
        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();
            document.setMargins(28f,28f,28f,28f);
            try (InputStream is = ReportGenerators.class.getResourceAsStream("/images/logo.JIT.png")) {
                if (is != null) {
                    byte[] bytes = is.readAllBytes();
                    Image img = Image.getInstance(bytes);
                    img.scaleToFit(100, 100);
                    img.setAlignment(Image.ALIGN_CENTER);
                    document.add(img);
                }
            } catch (Exception ignored) {}
            Paragraph title = new Paragraph("Baixas de Ferramentas", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            PdfPTable t = new PdfPTable(4);
            t.setWidthPercentage(100);
            t.addCell(headerCell("Data"));
            t.addCell(headerCell("Ferramenta ID"));
            t.addCell(headerCell("Qtd"));
            t.addCell(headerCell("Motivo"));
            for (BaixaFerramenta b : lista) {
                t.addCell(b.getDataBaixa().toString());
                t.addCell(String.valueOf(b.getFerramentaId()));
                t.addCell(NF.format(b.getQuantidade()));
                t.addCell(b.getMotivo());
            }
            document.add(t);
            document.close();
        }
    }

    public static void gerarManualPDF(String caminho) throws IOException, DocumentException {
        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();
            document.setMargins(28f,28f,28f,28f);
            try (InputStream is = ReportGenerators.class.getResourceAsStream("/images/logo.JIT.png")) {
                if (is != null) {
                    byte[] bytes = is.readAllBytes();
                    Image img = Image.getInstance(bytes);
                    img.scaleToFit(100, 100);
                    img.setAlignment(Image.ALIGN_CENTER);
                    document.add(img);
                }
            } catch (Exception ignored) {}
            Paragraph title = new Paragraph("Manual do Usuário - Gestor JIT", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));
            try (InputStream md = ReportGenerators.class.getResourceAsStream("/ManualUsuario.md")) {
                if (md != null) {
                    String text = new String(md.readAllBytes());
                    String[] lines = text.split("\\r?\\n");
                    for (String line : lines) {
                        if (line.startsWith("## ")) {
                            document.add(new Paragraph(line.substring(3), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13)));
                        } else if (line.startsWith("# ")) {
                            document.add(new Paragraph(line.substring(2), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
                        } else if (line.startsWith("![")) {
                            int s = line.indexOf("("); int e = line.indexOf(")");
                            if (s > 0 && e > s) {
                                String path = line.substring(s+1, e).trim();
                                try (InputStream imgIn = ReportGenerators.class.getResourceAsStream(path)) {
                                    if (imgIn != null) {
                                        byte[] b = imgIn.readAllBytes();
                                        Image im = Image.getInstance(b);
                                        im.scaleToFit(480, 320);
                                        im.setAlignment(Image.ALIGN_CENTER);
                                        document.add(im);
                                    }
                                } catch (Exception ignored) {}
                            }
                        } else {
                            document.add(new Paragraph(line));
                        }
                    }
                } else {
                    document.add(new Paragraph("Manual não disponível."));
                }
            }
            document.close();
        }
    }

    public static void gerarImpressaoPedidoCompraPDF(String caminho, PedidoCompra pedido, List<ItemPedidoCompra> itens) throws IOException, DocumentException {
        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();
            document.setMargins(28f,28f,28f,28f);
            try (InputStream is = ReportGenerators.class.getResourceAsStream("/images/logo.JIT.png")) {
                if (is != null) {
                    byte[] bytes = is.readAllBytes();
                    Image img = Image.getInstance(bytes);
                    img.scaleToFit(100, 100);
                    img.setAlignment(Image.ALIGN_CENTER);
                    document.add(img);
                }
            } catch (Exception ignored) {}
            Paragraph title = new Paragraph("Pedido de Compra Nº " + pedido.getNumeroPedido(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph("Data: " + pedido.getDataGeracao().toString()));
            document.add(new Paragraph("Status: " + pedido.getStatus()));
            document.add(new Paragraph(" "));
            PdfPTable t = new PdfPTable(4);
            t.setWidthPercentage(100);
            t.addCell(headerCell("Código"));
            t.addCell(headerCell("Material"));
            t.addCell(headerCell("Qtd Sugerida"));
            t.addCell(headerCell("Qtd Final"));
            for (ItemPedidoCompra i : itens) {
                t.addCell(i.getMaterialCodigo());
                t.addCell(i.getMaterialNome());
                t.addCell(NF.format(i.getQuantidadeSugerida()));
                t.addCell(NF.format(i.getQuantidadeFinal()));
            }
            document.add(t);
            document.close();
        }
    }

    public static void gerarImpressaoLiquidacaoPDF(String caminho, PedidoLiquidacao p) throws IOException, DocumentException {
        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();
            document.setMargins(28f,28f,28f,28f);
            try (InputStream is = ReportGenerators.class.getResourceAsStream("/images/logo.JIT.png")) {
                if (is != null) {
                    byte[] bytes = is.readAllBytes();
                    Image img = Image.getInstance(bytes);
                    img.scaleToFit(100, 100);
                    img.setAlignment(Image.ALIGN_CENTER);
                    document.add(img);
                }
            } catch (Exception ignored) {}
            Paragraph title = new Paragraph("Liquidação de Empenho Nº " + p.getNumeroLiquidacao(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph("Data do Pedido: " + p.getDataPedido().toString()));
            document.add(new Paragraph("Material: " + (p.getMaterialCodigo()!=null?p.getMaterialCodigo():"-") + " - " + (p.getMaterialNome()!=null?p.getMaterialNome():"-")));
            document.add(new Paragraph("Quantidade: " + NF.format(p.getQuantidade())));
            document.add(new Paragraph("Status: " + p.getStatus()));
            if (p.getDataEntradaFisica()!=null) document.add(new Paragraph("Data Entrada Física: " + p.getDataEntradaFisica().toString()));
            if (p.getObservacao()!=null) document.add(new Paragraph("Observação: " + p.getObservacao()));
            document.close();
        }
    }








}