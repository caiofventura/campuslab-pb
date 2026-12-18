import exception.RegraNegocioException;
import model.Emprestimo;
import model.Equipamento;
import model.ResponsavelLaboratorio;
import model.Solicitante;
import model.StatusEquipamento;
import model.Usuario;
import service.CampusLabService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class CampusLab {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CampusLabService service = new CampusLabService();

        ResponsavelLaboratorio responsavel = new ResponsavelLaboratorio(
                100001, "Carlos Mendes", "carlos@campuslab.edu.br", "Laboratorio Central"
        );
        Solicitante solicitante = new Solicitante(
                202601, "Caio Ventura", "caio@campuslab.edu.br", "Aluno"
        );
        Solicitante professor = new Solicitante(
                202602, "Leonardo Gloria", "leonardo@campuslab.edu.br", "Professor"
        );

        service.cadastrarUsuario(responsavel);
        service.cadastrarUsuario(solicitante);
        service.cadastrarUsuario(professor);

        service.cadastrarEquipamento(responsavel, new Equipamento(1001, "Notebook Dell", "i7 16GB", "Informatica"));
        service.cadastrarEquipamento(responsavel, new Equipamento(1002, "Projetor Epson", "Full HD", "Audiovisual"));
        service.cadastrarEquipamento(responsavel, new Equipamento(1003, "Camera Canon", "EOS 18-55mm", "Fotografia"));
        service.cadastrarEquipamento(responsavel, new Equipamento(1004, "Notebook Dell", "i7 16GB", "Informatica"));

        Usuario usuarioAtual = solicitante;
        LocalDate dataAtual = LocalDate.of(2026, 4, 10);
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n=== CAMPUSLAB (Data atual: " + dataAtual + ") ===");
            System.out.println(usuarioAtual.obterResumo());
            if (usuarioAtual.podeSolicitarEmprestimo()) {
                Solicitante s = (Solicitante) usuarioAtual;
                System.out.println("Emprestimos simultaneos: " + service.contarSimultaneos(s) + "/"
                        + CampusLabService.LIMITE_SIMULTANEO
                        + " | Em atraso: " + (service.possuiAtraso(s, dataAtual) ? "Sim" : "Nao"));
            }
            System.out.println("1 - Consultar equipamentos");
            System.out.println("2 - Solicitar emprestimo (Solicitante)");
            System.out.println("3 - Cancelar solicitacao (Solicitante)");
            System.out.println("4 - Analisar solicitacao e confirmar retirada (Responsavel)");
            System.out.println("5 - Registrar devolucao (Responsavel)");
            System.out.println("6 - Gerenciar manutencao (Responsavel)");
            System.out.println("7 - Avancar data atual (Simulacao de prazo)");
            System.out.println("8 - Alternar status ativo/inativo de usuario (Responsavel)");
            System.out.println("9 - Consultar historico de emprestimos");
            System.out.println("10 - Cadastrar novo equipamento (Responsavel)");
            System.out.println("11 - Trocar usuario logado (202601, 202602 ou 100001)");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opcao: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());

                switch (opcao) {
                    case 1:
                        System.out.println("\n--- Inventario CampusLab ---");
                        for (Equipamento eq : service.getEquipamentos()) {
                            System.out.println(eq);
                        }
                        int[] contagem = service.contarPorStatus();
                        StatusEquipamento[] listaStatus = StatusEquipamento.values();
                        System.out.println("Resumo do inventario:");
                        for (int i = 0; i < listaStatus.length; i++) {
                            System.out.println(" - " + listaStatus[i] + ": " + contagem[i]);
                        }
                        break;

                    case 2:
                        System.out.print("Informe o codigo de patrimonio (ex: 1001): ");
                        int patrimonioPedido = Integer.parseInt(scanner.nextLine().trim());
                        Emprestimo criado = service.solicitarEmprestimo(usuarioAtual, patrimonioPedido, dataAtual);
                        System.out.println("Solicitacao registrada: " + criado.exibirLinha(dataAtual));
                        break;

                    case 3:
                        System.out.print("Informe o ID do emprestimo para cancelar: ");
                        int idCancelar = Integer.parseInt(scanner.nextLine().trim());
                        service.cancelarSolicitacao(usuarioAtual, idCancelar);
                        System.out.println("Solicitacao #" + idCancelar + " cancelada. Equipamento voltou a ficar disponivel.");
                        break;

                    case 4:
                        System.out.print("Informe o ID da solicitacao pendente: ");
                        int idAnalise = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Digite 1 para Autorizar e confirmar retirada ou 2 para Rejeitar: ");
                        int decisao = Integer.parseInt(scanner.nextLine().trim());

                        if (decisao == 1) {
                            service.autorizarERetirar(usuarioAtual, idAnalise, dataAtual);
                            Emprestimo emp = service.buscarEmprestimo(idAnalise);
                            System.out.println("Emprestimo ativo. Devolucao prevista ate " + emp.getDataPrevistaDevolucao() + ".");
                        } else if (decisao == 2) {
                            service.rejeitarSolicitacao(usuarioAtual, idAnalise);
                            System.out.println("Solicitacao rejeitada. Equipamento retornou para disponivel.");
                        } else {
                            throw new IllegalArgumentException("Decisao invalida.");
                        }
                        break;

                    case 5:
                        System.out.print("Informe o ID do emprestimo para devolucao: ");
                        int idDev = Integer.parseInt(scanner.nextLine().trim());
                        service.registrarDevolucao(usuarioAtual, idDev, dataAtual);
                        Emprestimo devolvido = service.buscarEmprestimo(idDev);
                        long diasAtraso = devolvido.calcularDiasAtraso(dataAtual);
                        if (diasAtraso > 0) {
                            System.out.println("Devolucao registrada com " + diasAtraso + " dia(s) de atraso.");
                        } else {
                            System.out.println("Devolucao registrada dentro do prazo.");
                        }
                        break;

                    case 6:
                        System.out.print("Informe o codigo de patrimonio para manutencao: ");
                        int patManut = Integer.parseInt(scanner.nextLine().trim());
                        String msg = service.gerenciarManutencao(usuarioAtual, patManut);
                        System.out.println(msg);
                        break;

                    case 7:
                        System.out.print("Quantos dias deseja avancar? ");
                        int diasAvancar = Integer.parseInt(scanner.nextLine().trim());
                        if (diasAvancar <= 0) {
                            throw new IllegalArgumentException("Informe um numero positivo de dias.");
                        }
                        dataAtual = dataAtual.plusDays(diasAvancar);
                        System.out.println("Data atual atualizada para " + dataAtual + ".");
                        break;

                    case 8:
                        System.out.print("Informe a matricula do usuario alvo (ex: 202601): ");
                        int matAlvo = Integer.parseInt(scanner.nextLine().trim());
                        service.alternarStatusUsuario(usuarioAtual, matAlvo);
                        Usuario alterado = service.buscarUsuario(matAlvo);
                        System.out.println("Situacao cadastral alterada: " + alterado.obterResumo());
                        break;

                    case 9:
                        List<Emprestimo> historico = service.consultarHistorico(usuarioAtual);
                        System.out.println("\n--- Historico de Emprestimos ---");
                        if (historico.isEmpty()) {
                            System.out.println("Nenhum emprestimo registrado.");
                        } else {
                            for (Emprestimo emp : historico) {
                                System.out.println(emp.exibirLinha(dataAtual));
                            }
                        }
                        break;

                    case 10:
                        System.out.print("Codigo de patrimonio (numero): ");
                        int novoPat = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Nome do equipamento: ");
                        String novoNome = scanner.nextLine();
                        System.out.print("Descricao: ");
                        String novaDesc = scanner.nextLine();
                        String[] categorias = service.getCategorias();
                        for (int i = 0; i < categorias.length; i++) {
                            System.out.println((i + 1) + " - " + categorias[i]);
                        }
                        System.out.print("Escolha a categoria: ");
                        int idxCat = Integer.parseInt(scanner.nextLine().trim()) - 1;
                        if (idxCat < 0 || idxCat >= categorias.length) {
                            throw new IllegalArgumentException("Categoria invalida.");
                        }
                        Equipamento novoEq = new Equipamento(novoPat, novoNome, novaDesc, categorias[idxCat]);
                        service.cadastrarEquipamento(usuarioAtual, novoEq);
                        System.out.println("Equipamento cadastrado: " + novoEq);
                        break;

                    case 11:
                        System.out.println("\nUsuarios disponiveis:");
                        for (Usuario u : service.getUsuarios()) {
                            System.out.println(" - " + u.obterResumo());
                        }
                        System.out.print("Digite a matricula para logar: ");
                        int matLogin = Integer.parseInt(scanner.nextLine().trim());
                        usuarioAtual = service.buscarUsuario(matLogin);
                        System.out.println("Usuario alterado para: " + usuarioAtual.getNomeCompleto());
                        break;

                    case 0:
                        System.out.println("Encerrando CampusLab.");
                        break;

                    default:
                        System.out.println("Opcao invalida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada invalida: digite apenas numeros inteiros.");
            } catch (RegraNegocioException | IllegalArgumentException e) {
                System.out.println("Operacao negada: " + e.getMessage());
            }
        }

        scanner.close();
    }
}