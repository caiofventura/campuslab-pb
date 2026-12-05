import java.util.Scanner;

public class CampusLab {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String nomeUsuario = "Caio Ventura";
        int matriculaUsuario = 202601;
        boolean usuarioAtivo = true;
        int emprestimosSimultaneos = 0;
        int limiteSimultaneo = 2;
        int prazoMaximoDias = 7;
        int diaAtual = 10;
        int totalDevolucoesHistorico = 0;

        int patrimonio1 = 1001;
        String nomeEq1 = "Notebook Dell";
        String categoriaEq1 = "Informatica";
        int statusEq1 = 1;
        int retiradaEq1 = 0;
        int previstoEq1 = 0;

        int patrimonio2 = 1002;
        String nomeEq2 = "Projetor Epson";
        String categoriaEq2 = "Audiovisual";
        int statusEq2 = 1;
        int retiradaEq2 = 0;
        int previstoEq2 = 0;

        int patrimonio3 = 1003;
        String nomeEq3 = "Camera Canon";
        String categoriaEq3 = "Fotografia";
        int statusEq3 = 1;
        int retiradaEq3 = 0;
        int previstoEq3 = 0;

        int opcao = -1;

        while (opcao != 0) {
            boolean atraso1 = (statusEq1 == 3) && (diaAtual > previstoEq1);
            boolean atraso2 = (statusEq2 == 3) && (diaAtual > previstoEq2);
            boolean atraso3 = (statusEq3 == 3) && (diaAtual > previstoEq3);
            boolean possuiAtraso = atraso1 || atraso2 || atraso3;

            System.out.println("\n=== CAMPUSLAB (Dia atual: " + diaAtual + ") ===");
            System.out.println("Solicitante: " + nomeUsuario + " | Matricula: " + matriculaUsuario
                    + " | Ativo: " + (usuarioAtivo ? "Sim" : "Nao")
                    + " | Emprestimos simultaneos: " + emprestimosSimultaneos + "/" + limiteSimultaneo
                    + " | Em atraso: " + (possuiAtraso ? "Sim" : "Nao"));
            System.out.println("1 - Consultar equipamentos");
            System.out.println("2 - Solicitar emprestimo (Solicitante)");
            System.out.println("3 - Cancelar solicitacao (Solicitante)");
            System.out.println("4 - Analisar solicitacao e confirmar retirada (Responsavel)");
            System.out.println("5 - Registrar devolucao (Responsavel)");
            System.out.println("6 - Gerenciar manutencao (Responsavel)");
            System.out.println("7 - Avancar dia atual (Simulacao de prazo)");
            System.out.println("8 - Alternar status ativo/inativo do solicitante");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opcao: ");
            opcao = scanner.nextInt();

            switch (opcao) {
                case 1:
                    System.out.println("\n--- Inventario CampusLab ---");
                    exibirEquipamento(patrimonio1, nomeEq1, categoriaEq1, statusEq1, retiradaEq1, previstoEq1, diaAtual);
                    exibirEquipamento(patrimonio2, nomeEq2, categoriaEq2, statusEq2, retiradaEq2, previstoEq2, diaAtual);
                    exibirEquipamento(patrimonio3, nomeEq3, categoriaEq3, statusEq3, retiradaEq3, previstoEq3, diaAtual);
                    System.out.println("Historico de emprestimos finalizados: " + totalDevolucoesHistorico);
                    break;

                case 2:
                    if (!usuarioAtivo) {
                        System.out.println("Operacao negada: usuario com cadastro inativo.");
                        break;
                    }
                    if (possuiAtraso) {
                        System.out.println("Operacao negada: usuario possui equipamento com devolucao em atraso.");
                        break;
                    }
                    if (emprestimosSimultaneos >= limiteSimultaneo) {
                        System.out.println("Operacao negada: limite maximo de " + limiteSimultaneo + " emprestimos simultaneos atingido.");
                        break;
                    }

                    System.out.print("Informe o numero do equipamento (1, 2 ou 3): ");
                    int escolhaPedido = scanner.nextInt();

                    if (escolhaPedido == 1) {
                        if (statusEq1 == 1) {
                            statusEq1 = 2;
                            emprestimosSimultaneos++;
                            System.out.println("Solicitacao registrada. Equipamento " + patrimonio1 + " reservado e aguardando analise.");
                        } else {
                            System.out.println("Operacao negada: equipamento nao esta disponivel (" + textoStatus(statusEq1) + ").");
                        }
                    } else if (escolhaPedido == 2) {
                        if (statusEq2 == 1) {
                            statusEq2 = 2;
                            emprestimosSimultaneos++;
                            System.out.println("Solicitacao registrada. Equipamento " + patrimonio2 + " reservado e aguardando analise.");
                        } else {
                            System.out.println("Operacao negada: equipamento nao esta disponivel (" + textoStatus(statusEq2) + ").");
                        }
                    } else if (escolhaPedido == 3) {
                        if (statusEq3 == 1) {
                            statusEq3 = 2;
                            emprestimosSimultaneos++;
                            System.out.println("Solicitacao registrada. Equipamento " + patrimonio3 + " reservado e aguardando analise.");
                        } else {
                            System.out.println("Operacao negada: equipamento nao esta disponivel (" + textoStatus(statusEq3) + ").");
                        }
                    } else {
                        System.out.println("Equipamento invalido.");
                    }
                    break;

                case 3:
                    System.out.print("Informe o numero do equipamento para cancelar solicitacao (1, 2 ou 3): ");
                    int escolhaCancelar = scanner.nextInt();

                    if (escolhaCancelar == 1) {
                        if (statusEq1 == 2) {
                            statusEq1 = 1;
                            emprestimosSimultaneos--;
                            System.out.println("Solicitacao cancelada. Equipamento " + patrimonio1 + " voltou a ficar disponivel.");
                        } else if (statusEq1 == 3) {
                            System.out.println("Operacao negada: retirada ja registrada. Realize o processo de devolucao.");
                        } else {
                            System.out.println("Operacao negada: nao ha solicitacao aguardando analise para este equipamento.");
                        }
                    } else if (escolhaCancelar == 2) {
                        if (statusEq2 == 2) {
                            statusEq2 = 1;
                            emprestimosSimultaneos--;
                            System.out.println("Solicitacao cancelada. Equipamento " + patrimonio2 + " voltou a ficar disponivel.");
                        } else if (statusEq2 == 3) {
                            System.out.println("Operacao negada: retirada ja registrada. Realize o processo de devolucao.");
                        } else {
                            System.out.println("Operacao negada: nao ha solicitacao aguardando analise para este equipamento.");
                        }
                    } else if (escolhaCancelar == 3) {
                        if (statusEq3 == 2) {
                            statusEq3 = 1;
                            emprestimosSimultaneos--;
                            System.out.println("Solicitacao cancelada. Equipamento " + patrimonio3 + " voltou a ficar disponivel.");
                        } else if (statusEq3 == 3) {
                            System.out.println("Operacao negada: retirada ja registrada. Realize o processo de devolucao.");
                        } else {
                            System.out.println("Operacao negada: nao ha solicitacao aguardando analise para este equipamento.");
                        }
                    } else {
                        System.out.println("Equipamento invalido.");
                    }
                    break;

                case 4:
                    System.out.print("Informe o numero do equipamento com solicitacao pendente (1, 2 ou 3): ");
                    int escolhaAnalise = scanner.nextInt();
                    int statusSelecionado = 0;

                    if (escolhaAnalise == 1) {
                        statusSelecionado = statusEq1;
                    } else if (escolhaAnalise == 2) {
                        statusSelecionado = statusEq2;
                    } else if (escolhaAnalise == 3) {
                        statusSelecionado = statusEq3;
                    } else {
                        System.out.println("Equipamento invalido.");
                        break;
                    }

                    if (statusSelecionado != 2) {
                        System.out.println("Operacao negada: este equipamento nao possui solicitacao aguardando analise.");
                        break;
                    }

                    System.out.print("Digite 1 para Autorizar e confirmar retirada ou 2 para Rejeitar: ");
                    int decisao = scanner.nextInt();

                    if (decisao == 1) {
                        int dataPrevista = diaAtual + prazoMaximoDias;
                        if (escolhaAnalise == 1) {
                            statusEq1 = 3;
                            retiradaEq1 = diaAtual;
                            previstoEq1 = dataPrevista;
                        } else if (escolhaAnalise == 2) {
                            statusEq2 = 3;
                            retiradaEq2 = diaAtual;
                            previstoEq2 = dataPrevista;
                        } else {
                            statusEq3 = 3;
                            retiradaEq3 = diaAtual;
                            previstoEq3 = dataPrevista;
                        }
                        System.out.println("Emprestimo ativo. Retirada no dia " + diaAtual + " com devolucao prevista ate o dia " + dataPrevista + ".");
                    } else if (decisao == 2) {
                        if (escolhaAnalise == 1) {
                            statusEq1 = 1;
                        } else if (escolhaAnalise == 2) {
                            statusEq2 = 1;
                        } else {
                            statusEq3 = 1;
                        }
                        emprestimosSimultaneos--;
                        System.out.println("Solicitacao rejeitada. Equipamento retornou para disponivel.");
                    } else {
                        System.out.println("Decisao invalida.");
                    }
                    break;

                case 5:
                    System.out.print("Informe o numero do equipamento para devolucao (1, 2 ou 3): ");
                    int escolhaDev = scanner.nextInt();

                    if (escolhaDev == 1 && statusEq1 == 3) {
                        if (diaAtual > previstoEq1) {
                            System.out.println("Devolucao registrada com " + (diaAtual - previstoEq1) + " dia(s) de atraso.");
                        } else {
                            System.out.println("Devolucao registrada dentro do prazo.");
                        }
                        statusEq1 = 1;
                        retiradaEq1 = 0;
                        previstoEq1 = 0;
                        emprestimosSimultaneos--;
                        totalDevolucoesHistorico++;
                    } else if (escolhaDev == 2 && statusEq2 == 3) {
                        if (diaAtual > previstoEq2) {
                            System.out.println("Devolucao registrada com " + (diaAtual - previstoEq2) + " dia(s) de atraso.");
                        } else {
                            System.out.println("Devolucao registrada dentro do prazo.");
                        }
                        statusEq2 = 1;
                        retiradaEq2 = 0;
                        previstoEq2 = 0;
                        emprestimosSimultaneos--;
                        totalDevolucoesHistorico++;
                    } else if (escolhaDev == 3 && statusEq3 == 3) {
                        if (diaAtual > previstoEq3) {
                            System.out.println("Devolucao registrada com " + (diaAtual - previstoEq3) + " dia(s) de atraso.");
                        } else {
                            System.out.println("Devolucao registrada dentro do prazo.");
                        }
                        statusEq3 = 1;
                        retiradaEq3 = 0;
                        previstoEq3 = 0;
                        emprestimosSimultaneos--;
                        totalDevolucoesHistorico++;
                    } else {
                        System.out.println("Operacao negada: apenas emprestimos ativos podem receber devolucao.");
                    }
                    break;

                case 6:
                    System.out.print("Informe o numero do equipamento para manutencao (1, 2 ou 3): ");
                    int escolhaManut = scanner.nextInt();

                    if (escolhaManut == 1) {
                        if (statusEq1 == 1) {
                            statusEq1 = 4;
                            System.out.println("Equipamento " + patrimonio1 + " encaminhado para manutencao.");
                        } else if (statusEq1 == 4) {
                            statusEq1 = 1;
                            System.out.println("Equipamento " + patrimonio1 + " retornou da manutencao e esta disponivel.");
                        } else {
                            System.out.println("Operacao negada: somente equipamentos disponiveis podem ir para manutencao.");
                        }
                    } else if (escolhaManut == 2) {
                        if (statusEq2 == 1) {
                            statusEq2 = 4;
                            System.out.println("Equipamento " + patrimonio2 + " encaminhado para manutencao.");
                        } else if (statusEq2 == 4) {
                            statusEq2 = 1;
                            System.out.println("Equipamento " + patrimonio2 + " retornou da manutencao e esta disponivel.");
                        } else {
                            System.out.println("Operacao negada: somente equipamentos disponiveis podem ir para manutencao.");
                        }
                    } else if (escolhaManut == 3) {
                        if (statusEq3 == 1) {
                            statusEq3 = 4;
                            System.out.println("Equipamento " + patrimonio3 + " encaminhado para manutencao.");
                        } else if (statusEq3 == 4) {
                            statusEq3 = 1;
                            System.out.println("Equipamento " + patrimonio3 + " retornou da manutencao e esta disponivel.");
                        } else {
                            System.out.println("Operacao negada: somente equipamentos disponiveis podem ir para manutencao.");
                        }
                    } else {
                        System.out.println("Equipamento invalido.");
                    }
                    break;

                case 7:
                    System.out.print("Quantos dias deseja avancar? ");
                    int diasAvancar = scanner.nextInt();
                    if (diasAvancar > 0) {
                        diaAtual += diasAvancar;
                        System.out.println("Dia atual atualizado para " + diaAtual + ".");
                    } else {
                        System.out.println("Informe um numero positivo de dias.");
                    }
                    break;

                case 8:
                    usuarioAtivo = !usuarioAtivo;
                    System.out.println("Situacao cadastral do solicitante alterada para: " + (usuarioAtivo ? "Ativo" : "Inativo"));
                    break;

                case 0:
                    System.out.println("Encerrando CampusLab.");
                    break;

                default:
                    System.out.println("Opcao invalida.");
            }
        }

        scanner.close();
    }

    static String textoStatus(int status) {
        if (status == 1) {
            return "Disponivel";
        } else if (status == 2) {
            return "Reservado (Aguardando analise)";
        } else if (status == 3) {
            return "Emprestado (Ativo)";
        } else {
            return "Em Manutencao";
        }
    }

    static void exibirEquipamento(int patrimonio, String nome, String categoria, int status, int retirada, int previsto, int diaAtual) {
        String linha = "Patrimonio " + patrimonio + " | " + nome + " (" + categoria + ") | Status: " + textoStatus(status);
        if (status == 3) {
            linha += " | Retirada: dia " + retirada + " | Previsto: dia " + previsto;
            if (diaAtual > previsto) {
                linha += " [ATRASADO]";
            }
        }
        System.out.println(linha);
    }
}