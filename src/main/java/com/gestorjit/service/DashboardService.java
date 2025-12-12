package com.gestorjit.service;

import com.gestorjit.dao.FerramentaDAO;
import com.gestorjit.dao.MaterialDAO;
import com.gestorjit.dao.SaidaDesperdicioDAO;
import com.gestorjit.model.Ferramenta;
import com.gestorjit.model.Material;
import com.gestorjit.model.SaidaDesperdicio;

import java.util.List;

import com.gestorjit.dao.SaidaDAO;
import com.gestorjit.model.Saida;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;

public class DashboardService {

    private final MaterialDAO materialDAO;
    private final FerramentaDAO ferramentaDAO;
    private final SaidaDesperdicioDAO desperdicioDAO;
    private final SaidaDAO saidaDAO;

    public DashboardService() {
        this.materialDAO = new MaterialDAO();
        this.ferramentaDAO = new FerramentaDAO();
        this.desperdicioDAO = new SaidaDesperdicioDAO();
        this.saidaDAO = new SaidaDAO();
    }

    public int getTotalEstoqueFisico() {
        List<Material> materiais = materialDAO.listarTodos();
        return materiais.stream().mapToInt(Material::getEstoqueFisicoTotal).sum();
    }

    public int getTotalSaldoEmpenho() {
        List<Material> materiais = materialDAO.listarTodos();
        return materiais.stream().mapToInt(Material::getSaldoEmpenho).sum();
    }

    public int getTotalDesperdicioItens() {
        List<SaidaDesperdicio> saidas = desperdicioDAO.listarTodas();
        return saidas.stream().mapToInt(SaidaDesperdicio::getQuantidade).sum();
    }

    public int getTotalFerramentas() {
        List<Ferramenta> ferramentas = ferramentaDAO.listarTodas();
        return ferramentas.stream().mapToInt(Ferramenta::getQuantidadeTotal).sum();
    }

    public int getFerramentasEmUso() {
        List<Ferramenta> ferramentas = ferramentaDAO.listarTodas();
        int total = ferramentas.stream().mapToInt(Ferramenta::getQuantidadeTotal).sum();
        int disponiveis = ferramentas.stream().mapToInt(Ferramenta::getQuantidadeDisponivel).sum();
        return total - disponiveis; // Em uso = Total - Disponíveis
    }

    /**
     * Retorna o total de saídas diárias nos últimos X dias.
     * Retorno: Map<Data (String), Quantidade (Integer)> ordenado cronologicamente.
     */
    public Map<String, Integer> getSaidasUltimosDias(int dias) {
        LocalDate limite = LocalDate.now().minusDays(dias);
        List<Saida> todasSaidas = saidaDAO.listarTodas();

        // Filtrar e Agrupar
        Map<String, Integer> agrupado = todasSaidas.stream()
                .filter(s -> !s.getDataSaida().isBefore(limite)) // Apenas recentes
                .collect(Collectors.groupingBy(
                        s -> s.getDataSaida().toString(),
                        Collectors.summingInt(Saida::getQuantidade)));

        // Ordenar por data
        return agrupado.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new));
    }

    /**
     * Retorna a quantidade total de desperdício por motivo.
     */
    public Map<String, Integer> getDesperdicioPorMotivo() {
        List<SaidaDesperdicio> saidas = desperdicioDAO.listarTodas();
        return saidas.stream()
                .collect(Collectors.groupingBy(
                        SaidaDesperdicio::getMotivo,
                        Collectors.summingInt(SaidaDesperdicio::getQuantidade)));
    }
}
