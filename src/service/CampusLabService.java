package service;

import exception.RegraNegocioException;
import model.Emprestimo;
import model.Equipamento;
import model.Solicitante;
import model.StatusEquipamento;
import model.Usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CampusLabService {

    public static final int LIMITE_SIMULTANEO = 2;
    private static final String[] CATEGORIAS = {
            "Informatica",
            "Audiovisual",
            "Fotografia",
            "Audio"
    };

    private List<Usuario> usuarios = new ArrayList<>();
    private List<Equipamento> equipamentos = new ArrayList<>();
    private List<Emprestimo> emprestimos = new ArrayList<>();
    private int proximoId = 1;

    public String[] getCategorias() {
        return CATEGORIAS;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public List<Equipamento> getEquipamentos() {
        return equipamentos;
    }

    public void cadastrarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario obrigatorio.");
        }
        for (Usuario u : usuarios) {
            if (u.getMatricula() == usuario.getMatricula()) {
                throw new RegraNegocioException("Matricula ja cadastrada: " + usuario.getMatricula());
            }
        }
        usuarios.add(usuario);
    }

    public Usuario buscarUsuario(int matricula) {
        for (Usuario u : usuarios) {
            if (u.getMatricula() == matricula) {
                return u;
            }
        }
        throw new RegraNegocioException("Usuario nao encontrado para a matricula " + matricula + ".");
    }

    public void cadastrarEquipamento(Usuario operador, Equipamento eq) {
        validarResponsavel(operador);
        if (eq == null) {
            throw new IllegalArgumentException("Equipamento obrigatorio.");
        }
        for (Equipamento e : equipamentos) {
            if (e.getCodigoPatrimonio() == eq.getCodigoPatrimonio()) {
                throw new RegraNegocioException("Codigo de patrimonio ja cadastrado: " + eq.getCodigoPatrimonio());
            }
        }
        equipamentos.add(eq);
    }

    public Equipamento buscarEquipamento(int patrimonio) {
        for (Equipamento e : equipamentos) {
            if (e.getCodigoPatrimonio() == patrimonio) {
                return e;
            }
        }
        throw new RegraNegocioException("Equipamento nao encontrado para o patrimonio " + patrimonio + ".");
    }

    public Emprestimo buscarEmprestimo(int idEmp) {
        for (Emprestimo emp : emprestimos) {
            if (emp.getId() == idEmp) {
                return emp;
            }
        }
        throw new RegraNegocioException("Emprestimo nao encontrado para o ID " + idEmp + ".");
    }

    public Emprestimo solicitarEmprestimo(Usuario usuario, int patrimonio, LocalDate dataAtual) {
        if (usuario == null || !usuario.podeSolicitarEmprestimo()) {
            throw new RegraNegocioException("Apenas usuarios com perfil Solicitante podem pedir emprestimo.");
        }
        Solicitante solicitante = (Solicitante) usuario;
        if (!solicitante.isAtivo()) {
            throw new RegraNegocioException("Usuario com cadastro inativo.");
        }
        validarAtrasoELimite(solicitante, dataAtual);

        Equipamento eq = buscarEquipamento(patrimonio);
        eq.reservar();

        Emprestimo novo = new Emprestimo(proximoId, solicitante, eq, dataAtual);
        proximoId++;
        emprestimos.add(novo);
        return novo;
    }

    public void cancelarSolicitacao(Usuario usuario, int idEmp) {
        if (usuario == null || !usuario.podeSolicitarEmprestimo()) {
            throw new RegraNegocioException("Apenas solicitantes podem cancelar solicitacoes.");
        }
        Emprestimo emp = buscarEmprestimo(idEmp);
        emp.cancelar((Solicitante) usuario);
    }

    public void autorizarERetirar(Usuario operador, int idEmp, LocalDate dataAtual) {
        validarResponsavel(operador);
        Emprestimo emp = buscarEmprestimo(idEmp);
        emp.autorizarERetirar(dataAtual);
    }

    public void rejeitarSolicitacao(Usuario operador, int idEmp) {
        validarResponsavel(operador);
        Emprestimo emp = buscarEmprestimo(idEmp);
        emp.rejeitar();
    }

    public void registrarDevolucao(Usuario operador, int idEmp, LocalDate dataAtual) {
        validarResponsavel(operador);
        Emprestimo emp = buscarEmprestimo(idEmp);
        emp.registrarDevolucao(dataAtual);
    }

    public String gerenciarManutencao(Usuario operador, int patrimonio) {
        validarResponsavel(operador);
        Equipamento eq = buscarEquipamento(patrimonio);
        if (eq.getStatus() == StatusEquipamento.EM_MANUTENCAO) {
            eq.concluirManutencao();
            return "Equipamento " + patrimonio + " retornou da manutencao e esta disponivel.";
        } else {
            eq.enviarParaManutencao();
            return "Equipamento " + patrimonio + " encaminhado para manutencao.";
        }
    }

    public void alternarStatusUsuario(Usuario operador, int matriculaAlvo) {
        validarResponsavel(operador);
        Usuario alvo = buscarUsuario(matriculaAlvo);
        if (alvo.isAtivo()) {
            alvo.inativar();
        } else {
            alvo.ativar();
        }
    }

    public List<Emprestimo> consultarHistorico(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario obrigatorio.");
        }
        if (usuario.podeGerenciarLaboratorio()) {
            return emprestimos;
        }
        List<Emprestimo> meus = new ArrayList<>();
        for (Emprestimo emp : emprestimos) {
            if (emp.getSolicitante().getMatricula() == usuario.getMatricula()) {
                meus.add(emp);
            }
        }
        return meus;
    }

    public int contarSimultaneos(Solicitante solicitante) {
        int total = 0;
        for (Emprestimo emp : emprestimos) {
            if (emp.getSolicitante().getMatricula() == solicitante.getMatricula()
                    && emp.ocupaLimiteSimultaneo()) {
                total++;
            }
        }
        return total;
    }

    public boolean possuiAtraso(Solicitante solicitante, LocalDate dataAtual) {
        for (Emprestimo emp : emprestimos) {
            if (emp.getSolicitante().getMatricula() == solicitante.getMatricula()
                    && emp.estaAtrasado(dataAtual)) {
                return true;
            }
        }
        return false;
    }

    public int[] contarPorStatus() {
        int[] totais = new int[StatusEquipamento.values().length];
        for (Equipamento eq : equipamentos) {
            totais[eq.getStatus().ordinal()]++;
        }
        return totais;
    }

    private void validarAtrasoELimite(Solicitante solicitante, LocalDate dataAtual) {
        if (possuiAtraso(solicitante, dataAtual)) {
            throw new RegraNegocioException("Usuario possui equipamento com devolucao em atraso.");
        }
        if (contarSimultaneos(solicitante) >= LIMITE_SIMULTANEO) {
            throw new RegraNegocioException("Limite maximo de " + LIMITE_SIMULTANEO + " emprestimos simultaneos atingido.");
        }
    }

    private void validarResponsavel(Usuario usuario) {
        if (usuario == null || !usuario.podeGerenciarLaboratorio()) {
            throw new RegraNegocioException("Operacao permitida apenas para Responsavel pelo Laboratorio.");
        }
    }
}