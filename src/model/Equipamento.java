package model;

import exception.RegraNegocioException;

public class Equipamento {

    private int codigoPatrimonio;
    private String nome;
    private String descricao;
    private String categoria;
    private StatusEquipamento status;

    public Equipamento(int codigoPatrimonio, String nome, String descricao, String categoria) {
        if (codigoPatrimonio <= 0) {
            throw new IllegalArgumentException("Codigo de patrimonio invalido.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do equipamento obrigatorio.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descricao obrigatoria.");
        }
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("Categoria obrigatoria.");
        }
        this.codigoPatrimonio = codigoPatrimonio;
        this.nome = nome.trim();
        this.descricao = descricao.trim();
        this.categoria = categoria.trim();
        this.status = StatusEquipamento.DISPONIVEL;
    }

    public int getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public StatusEquipamento getStatus() {
        return status;
    }

    public void reservar() {
        if (status != StatusEquipamento.DISPONIVEL) {
            throw new RegraNegocioException("Equipamento nao esta disponivel (" + status + ").");
        }
        status = StatusEquipamento.RESERVADO;
    }

    public void confirmarEmprestimo() {
        if (status != StatusEquipamento.RESERVADO) {
            throw new RegraNegocioException("Equipamento precisa estar reservado para confirmar emprestimo.");
        }
        status = StatusEquipamento.EMPRESTADO;
    }

    public void liberarDisponibilidade() {
        if (status != StatusEquipamento.RESERVADO && status != StatusEquipamento.EMPRESTADO) {
            throw new RegraNegocioException("Equipamento nao esta reservado nem emprestado.");
        }
        status = StatusEquipamento.DISPONIVEL;
    }

    public void enviarParaManutencao() {
        if (status != StatusEquipamento.DISPONIVEL) {
            throw new RegraNegocioException("Somente equipamentos disponiveis podem ir para manutencao.");
        }
        status = StatusEquipamento.EM_MANUTENCAO;
    }

    public void concluirManutencao() {
        if (status != StatusEquipamento.EM_MANUTENCAO) {
            throw new RegraNegocioException("Equipamento nao esta em manutencao.");
        }
        status = StatusEquipamento.DISPONIVEL;
    }

    @Override
    public String toString() {
        return "Patrimonio " + codigoPatrimonio + " | " + nome + " (" + categoria + ") | "
                + descricao + " | Status: " + status;
    }
}