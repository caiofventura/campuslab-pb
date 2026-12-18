package model;

public abstract class Usuario {

    private int matricula;
    private String nomeCompleto;
    private String email;
    private boolean ativo;

    public Usuario(int matricula, String nomeCompleto, String email) {
        if (matricula <= 0) {
            throw new IllegalArgumentException("Matricula invalida.");
        }
        if (nomeCompleto == null || nomeCompleto.isBlank()) {
            throw new IllegalArgumentException("Nome completo obrigatorio.");
        }
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalido.");
        }
        this.matricula = matricula;
        this.nomeCompleto = nomeCompleto.trim();
        this.email = email.trim();
        this.ativo = true;
    }

    public int getMatricula() {
        return matricula;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }

    public abstract boolean podeSolicitarEmprestimo();

    public abstract boolean podeGerenciarLaboratorio();

    public abstract String obterPapel();

    public String obterResumo() {
        return "Matricula: " + matricula + " | " + nomeCompleto + " | " + obterPapel()
                + " | Ativo: " + (ativo ? "Sim" : "Nao");
    }
}