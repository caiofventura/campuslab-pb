package model;

public class ResponsavelLaboratorio extends Usuario {

    private String setor;

    public ResponsavelLaboratorio(int matricula, String nomeCompleto, String email, String setor) {
        super(matricula, nomeCompleto, email);
        if (setor == null || setor.isBlank()) {
            throw new IllegalArgumentException("Setor obrigatorio.");
        }
        this.setor = setor.trim();
    }

    public String getSetor() {
        return setor;
    }

    @Override
    public boolean podeSolicitarEmprestimo() {
        return false;
    }

    @Override
    public boolean podeGerenciarLaboratorio() {
        return true;
    }

    @Override
    public String obterPapel() {
        return "Responsavel (" + setor + ")";
    }
}