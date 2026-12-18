package model;

import exception.RegraNegocioException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprestimo {

    public static final int PRAZO_PADRAO_DIAS = 7;

    private int id;
    private Solicitante solicitante;
    private Equipamento equipamento;
    private LocalDate dataSolicitacao;
    private LocalDate dataRetirada;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataEfetivaDevolucao;
    private StatusEmprestimo status;

    public Emprestimo(int id, Solicitante solicitante, Equipamento equipamento, LocalDate dataSolicitacao) {
        if (id <= 0 || solicitante == null || equipamento == null || dataSolicitacao == null) {
            throw new IllegalArgumentException("Dados invalidos para criar emprestimo.");
        }
        this.id = id;
        this.solicitante = solicitante;
        this.equipamento = equipamento;
        this.dataSolicitacao = dataSolicitacao;
        this.status = StatusEmprestimo.AGUARDANDO_ANALISE;
    }

    public int getId() {
        return id;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataEfetivaDevolucao() {
        return dataEfetivaDevolucao;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    public void autorizarERetirar(LocalDate dataRetirada) {
        if (dataRetirada == null) {
            throw new IllegalArgumentException("Data de retirada obrigatoria.");
        }
        if (status != StatusEmprestimo.AGUARDANDO_ANALISE) {
            throw new RegraNegocioException("Apenas solicitacoes aguardando analise podem ser autorizadas.");
        }
        equipamento.confirmarEmprestimo();
        this.dataRetirada = dataRetirada;
        this.dataPrevistaDevolucao = dataRetirada.plusDays(PRAZO_PADRAO_DIAS);
        this.status = StatusEmprestimo.ATIVO;
    }

    public void rejeitar() {
        if (status != StatusEmprestimo.AGUARDANDO_ANALISE) {
            throw new RegraNegocioException("Apenas solicitacoes aguardando analise podem ser rejeitadas.");
        }
        equipamento.liberarDisponibilidade();
        this.status = StatusEmprestimo.REJEITADO;
    }

    public void cancelar(Solicitante usuario) {
        if (usuario == null || usuario.getMatricula() != solicitante.getMatricula()) {
            throw new RegraNegocioException("Somente o solicitante titular pode cancelar este pedido.");
        }
        if (status == StatusEmprestimo.ATIVO) {
            throw new RegraNegocioException("Retirada ja registrada. Realize o processo de devolucao.");
        }
        if (status != StatusEmprestimo.AGUARDANDO_ANALISE) {
            throw new RegraNegocioException("Nao ha solicitacao aguardando analise para cancelar.");
        }
        equipamento.liberarDisponibilidade();
        this.status = StatusEmprestimo.CANCELADO;
    }

    public void registrarDevolucao(LocalDate dataDevolucao) {
        if (dataDevolucao == null) {
            throw new IllegalArgumentException("Data de devolucao obrigatoria.");
        }
        if (status != StatusEmprestimo.ATIVO) {
            throw new RegraNegocioException("Apenas emprestimos ativos podem receber devolucao.");
        }
        if (dataDevolucao.isBefore(dataRetirada)) {
            throw new IllegalArgumentException("Data de devolucao nao pode ser anterior a retirada.");
        }
        equipamento.liberarDisponibilidade();
        this.dataEfetivaDevolucao = dataDevolucao;
        this.status = StatusEmprestimo.FINALIZADO;
    }

    public boolean estaAtrasado(LocalDate dataAtual) {
        return status == StatusEmprestimo.ATIVO
                && dataPrevistaDevolucao != null
                && dataAtual.isAfter(dataPrevistaDevolucao);
    }

    public long calcularDiasAtraso(LocalDate dataAtual) {
        if (dataPrevistaDevolucao == null) {
            return 0;
        }
        LocalDate dataFim = (status == StatusEmprestimo.FINALIZADO && dataEfetivaDevolucao != null)
                ? dataEfetivaDevolucao
                : dataAtual;
        if (dataFim.isAfter(dataPrevistaDevolucao)) {
            return ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataFim);
        }
        return 0;
    }

    public boolean ocupaLimiteSimultaneo() {
        return status == StatusEmprestimo.AGUARDANDO_ANALISE || status == StatusEmprestimo.ATIVO;
    }

    public String exibirLinha(LocalDate dataAtual) {
        String linha = "Emprestimo #" + id + " | Patrimonio " + equipamento.getCodigoPatrimonio()
                + " (" + equipamento.getNome() + ") | Solicitante: " + solicitante.getNomeCompleto()
                + " | Status: " + status + " | Pedido: " + dataSolicitacao;
        if (dataRetirada != null) {
            linha += " | Retirada: " + dataRetirada + " | Previsto: " + dataPrevistaDevolucao;
        }
        if (dataEfetivaDevolucao != null) {
            linha += " | Devolvido: " + dataEfetivaDevolucao;
        }
        if (estaAtrasado(dataAtual)) {
            linha += " [ATRASADO: " + calcularDiasAtraso(dataAtual) + " dia(s)]";
        }
        return linha;
    }
}