package model;

public class Solicitante extends Usuario {

    private String tipoVinculo;

    public Solicitante(int matricula, String nomeCompleto, String email, String tipoVinculo) {
        super(matricula, nomeCompleto, email);
        if (tipoVinculo == null || tipoVinculo.isBlank()) {
            throw new IllegalArgumentException("Tipo de vinculo obrigatorio.");
        }
        this.tipoVinculo = tipoVinculo.trim();
    }

    public String getTipoVinculo() {
        return tipoVinculo;
    }

    @Override
    public boolean podeSolicitarEmprestimo() {
        return true;
    }

    @Override
    public boolean podeGerenciarLaboratorio() {
        return false;
    }

    @Override
    public String obterPapel() {
        return "Solicitante (" + tipoVinculo + ")";
    }
}