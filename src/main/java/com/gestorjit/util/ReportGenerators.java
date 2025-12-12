package com.gestorjit.util;

import com.gestorjit.dao.EntradaDAO;
import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.dao.RequisicaoFerramentaDAO;
import com.gestorjit.dao.SaidaDAO;
import com.gestorjit.dao.SaidaDesperdicioDAO;
import com.gestorjit.model.Entrada;
import com.gestorjit.model.Material;
import com.gestorjit.model.RequisicaoFerramenta;
import com.gestorjit.model.Saida;
import com.gestorjit.model.SaidaDesperdicio;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class ReportGenerators {

    public static void gerarRelatorioEstoquePDF(String caminho) throws IOException, DocumentException {
        MaterialDAO dao = new MaterialDAO();
        List<Material> lista = dao.listarTodos();

        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();

            document.add(new Paragraph("Relatório de Estoque Atualizado - Gestor JIT"));
            document.add(new Paragraph(" ")); // Espaço

            PdfPTable table = new PdfPTable(6); // Colunas: Cod, Desc, Unid, Fisico, Empenho, Suprimento
            String[] headers = { "Código", "Descrição", "Unid.", "Físico Total", "Saldo Empenho", "Ent. Suprimento" };

            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h));
                table.addCell(cell);
            }

            for (Material m : lista) {
                table.addCell(m.getCodigo());
                table.addCell(m.getDescricao());
                table.addCell(m.getUnidade());
                table.addCell(String.valueOf(m.getEstoqueFisicoTotal()));
                table.addCell(String.valueOf(m.getSaldoEmpenho()));
                table.addCell(String.valueOf(m.getSaldoSuprimento()));
            }

            document.add(table);
            document.close();
        }
    }

    public static void gerarRelatorioEntradasPDF(String caminho, String filtroTipo)
            throws IOException, DocumentException {
        EntradaDAO dao = new EntradaDAO();
        List<Entrada> lista = dao.listarTodas();

        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();

            String titulo = (filtroTipo == null) ? "Relatório Geral de Entradas"
                    : "Relatório de Entradas - " + filtroTipo;
            document.add(new Paragraph(titulo));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.addCell("Data");
            table.addCell("Tipo");
            table.addCell("Material");
            table.addCell("Qtd");
            table.addCell("Valor Total");

            for (Entrada e : lista) {
                if (filtroTipo == null || e.getTipo().equalsIgnoreCase(filtroTipo)) {
                    table.addCell(e.getDataEntrada().toString());
                    table.addCell(e.getTipo());
                    table.addCell(e.getMaterialNome());
                    table.addCell(String.valueOf(e.getQuantidade()));
                    table.addCell(String.format("R$ %.2f", e.getValorTotal()));
                }
            }

            document.add(table);
            document.close();
        }
    }

    public static void gerarRelatorioSaidasPDF(String caminho) throws IOException, DocumentException {
        SaidaDAO dao = new SaidaDAO();
        List<Saida> lista = dao.listarTodas();

        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();

            document.add(new Paragraph("Relatório de Saídas (Requisições)"));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.addCell("Data");
            table.addCell("Material");
            table.addCell("Código");
            table.addCell("Qtd");
            table.addCell("Observação");

            for (Saida s : lista) {
                table.addCell(s.getDataSaida().toString());
                table.addCell(s.getMaterialNome());
                table.addCell(s.getMaterialCodigo() != null ? s.getMaterialCodigo() : "-");
                table.addCell(String.valueOf(s.getQuantidade()));
                table.addCell(s.getObservacao() != null ? s.getObservacao() : "-");
            }

            document.add(table);
            document.close();
        }
    }

    // ===================== EXPORTAÇÃO EXCEL (.XLSX) =====================

    public static void gerarRelatorioEstoqueExcel(String caminho) throws IOException {
        MaterialDAO dao = new MaterialDAO();
        List<Material> lista = dao.listarTodos();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Estoque");

            // Estilo para cabeçalhos
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Cabeçalhos
            Row headerRow = sheet.createRow(0);
            String[] headers = { "Código", "Descrição", "Unidade", "Estoque Físico", "Saldo Empenho",
                    "Saldo Suprimento" };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dados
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

            // Auto-ajuste das colunas
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Salvar arquivo
            try (FileOutputStream fos = new FileOutputStream(caminho)) {
                workbook.write(fos);
            }
        }
    }

    public static void gerarRelatorioEntradasExcel(String caminho, String filtroTipo) throws IOException {
        EntradaDAO dao = new EntradaDAO();
        List<Entrada> lista = dao.listarTodas();

        try (Workbook workbook = new XSSFWorkbook()) {
            String sheetName = (filtroTipo == null) ? "Entradas Geral" : "Entradas " + filtroTipo;
            Sheet sheet = workbook.createSheet(sheetName);

            // Estilo para cabeçalhos
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Cabeçalhos
            Row headerRow = sheet.createRow(0);
            String[] headers = { "Data", "Tipo", "Material", "Quantidade", "Valor Total" };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dados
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

            // Auto-ajuste das colunas
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Salvar arquivo
            try (FileOutputStream fos = new FileOutputStream(caminho)) {
                workbook.write(fos);
            }
        }
    }

    public static void gerarRelatorioSaidasExcel(String caminho) throws IOException {
        SaidaDAO dao = new SaidaDAO();
        List<Saida> lista = dao.listarTodas();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Saídas");

            // Estilo para cabeçalhos
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Cabeçalhos
            Row headerRow = sheet.createRow(0);
            String[] headers = { "Data", "Material", "Código", "Quantidade", "Observação" };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Dados
            int rowNum = 1;
            for (Saida s : lista) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(s.getDataSaida().toString());
                row.createCell(1).setCellValue(s.getMaterialNome());
                row.createCell(2).setCellValue(s.getMaterialCodigo() != null ? s.getMaterialCodigo() : "-");
                row.createCell(3).setCellValue(s.getQuantidade());
                row.createCell(4).setCellValue(s.getObservacao() != null ? s.getObservacao() : "-");
            }

            // Auto-ajuste das colunas
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Salvar arquivo
            try (FileOutputStream fos = new FileOutputStream(caminho)) {
                workbook.write(fos);
            }
        }
    }

    public static void gerarRelatorioEstoqueBaixoPDF(String caminho) throws IOException, DocumentException {
        MaterialDAO dao = new MaterialDAO();
        List<Material> lista = dao.listarTodos();

        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();

            document.add(new Paragraph("Relatório de Estoque Mínimo / Crítico"));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.addCell("Código");
            table.addCell("Descrição");
            table.addCell("Mínimo");
            table.addCell("Atual");

            for (Material m : lista) {
                if (m.isAbaixoDoMinimo()) {
                    table.addCell(m.getCodigo());
                    table.addCell(m.getDescricao());
                    table.addCell(String.valueOf(m.getEstoqueMinimo()));
                    PdfPCell cell = new PdfPCell(new Phrase(String.valueOf(m.getEstoqueFisicoTotal())));
                    table.addCell(cell);
                }
            }
            document.add(table);
            document.close();
        }
    }

    public static void gerarRelatorioFerramentasEmUsoPDF(String caminho) throws IOException, DocumentException {
        RequisicaoFerramentaDAO dao = new RequisicaoFerramentaDAO();
        List<RequisicaoFerramenta> lista = dao.listarEmUso();

        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();

            document.add(new Paragraph("Relatório de Ferramentas em Uso (Empréstimos Ativos)"));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.addCell("Data Retirada");
            table.addCell("Ferramenta");
            table.addCell("Funcionário");
            table.addCell("Status");

            for (RequisicaoFerramenta r : lista) {
                table.addCell(r.getDataRetirada().toString());
                table.addCell(r.getFerramentaNome());
                table.addCell(r.getFuncionarioNome());
                table.addCell(r.getStatus());
            }
            document.add(table);
            document.close();
        }
    }

    public static void gerarRelatorioDesperdicioPDF(String caminho) throws IOException, DocumentException {
        SaidaDesperdicioDAO dao = new SaidaDesperdicioDAO();
        List<SaidaDesperdicio> lista = dao.listarTodas();

        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();

            document.add(new Paragraph("Relatório de Desperdícios / Avarias"));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.addCell("Data");
            table.addCell("Material");
            table.addCell("Qtd");
            table.addCell("Motivo");
            table.addCell("Justificativa");

            for (SaidaDesperdicio s : lista) {
                table.addCell(s.getDataSaida().toString());
                table.addCell(s.getMaterialNome());
                table.addCell(String.valueOf(s.getQuantidade()));
                table.addCell(s.getMotivo());
                table.addCell(s.getJustificativa());
            }
            document.add(table);
            document.close();
        }
    }
}
