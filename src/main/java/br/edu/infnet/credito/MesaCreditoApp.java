package br.edu.infnet.credito;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class MesaCreditoApp {

    private static int tentativasOperacao = 0;

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("|     Bem vindo a Mesa de Crédito          |");
        System.out.println("============================================");
        System.out.println("Versão do Java: " + System.getProperty("java.version"));
        System.out.println("Sistema Operacional: " + System.getProperty("os.name"));
        System.out.println();

        Scanner input = new Scanner(System.in);
        input.useLocale(Locale.US);

        List<DossieSolicitacaoCredito> carteiraDossies = new ArrayList<>();
        List<AvalDesembolso> avaliaveis = new ArrayList<>();
        ArquivoMesas arquivoMesas = new ArquivoMesas();
        PersistenciaJsonService persistencia = new PersistenciaJsonService();

        int opcao = -1;

        do {
            System.out.println("\n--- ROTINA MESA DE CRÉDITO ---");
            System.out.println("1  - Cadastrar Novo Dossiê (PF ou PJ)");
            System.out.println("2  - Listar Dossiês Cadastrados");
            System.out.println("3  - Confirmar Desembolso (Exceção + finally + .txt)");
            System.out.println("4  - Alterar Valor Solicitado (Validação Ex. 6)");
            System.out.println("5  - Localizar Dossiê no Arquivo 2D (Busca Binária)");
            System.out.println("6  - Salvar Carteira em JSON (Jackson)");
            System.out.println("7  - Carregar Carteira do JSON (Jackson)");
            System.out.println("8  - Resumo da Carteira (Record, Categorias e Risco)");
            System.out.println("9  - Filtrar Dossiês com Lambda (FiltroDossie)");
            System.out.println("10 - Apresentar Destaque Especial (Pattern Matching)");
            System.out.println("11 - Testar Lote Textual e Sobrecarga (Ex. 4 e 5)");
            System.out.println("12 - Avaliar Elegibilidade Polimórfica (Ex. 8)");
            System.out.println("0  - SAIR");
            System.out.print("Digite a opção desejada: ");

            try {
                opcao = input.nextInt();
                input.nextLine();

                switch (opcao) {
                    case 1:
                        cadastrarDossie(input, carteiraDossies, avaliaveis);
                        break;
                    case 2:
                        listarDossies(carteiraDossies);
                        break;
                    case 3:
                        confirmarDesembolso(input, carteiraDossies, persistencia);
                        break;
                    case 4:
                        alterarValor(input, carteiraDossies);
                        break;
                    case 5:
                        localizarNoArquivo(input, arquivoMesas);
                        break;
                    case 6:
                        salvarJson(carteiraDossies, persistencia);
                        break;
                    case 7:
                        carregarJson(carteiraDossies, avaliaveis, persistencia);
                        break;
                    case 8:
                        exibirResumo(carteiraDossies);
                        break;
                    case 9:
                        executarFiltros(input, carteiraDossies);
                        break;
                    case 10:
                        exibirDestaque(carteiraDossies);
                        break;
                    case 11:
                        executarTesteLote();
                        break;
                    case 12:
                        avaliarElegibilidadePolimorfica(avaliaveis);
                        break;
                    case 0:
                        System.out.println("Mesa de Crédito encerrada.");
                        break;
                    default:
                        System.out.println("Opção inválida. Escolha um número entre 0 e 12.");
                        break;
                }
            } catch (InputMismatchException e) {
                System.out.println("Erro na entrada: digite apenas números válidos (use ponto para decimais).");
                input.nextLine();
            }

        } while (opcao != 0);

        input.close();
    }

    private static void cadastrarDossie(
            Scanner input,
            List<DossieSolicitacaoCredito> carteira,
            List<AvalDesembolso> avaliaveis) {

        System.out.print("Tipo (1 - Pessoa Física | 2 - Pessoa Jurídica): ");
        int tipo = input.nextInt();
        input.nextLine();
        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo inválido. Cadastro cancelado.");
            return;
        }

        System.out.print("Número do dossiê (ex.: DOS-1001): ");
        String codigo = ValidadorDossieUtil.normalizarCodigo(input.nextLine());
        if (!ValidadorDossieUtil.validarCodigo(codigo)) {
            System.out.println("Aviso: código fora do padrão 3 letras + 4 dígitos (ex.: DOS1001).");
        }

        System.out.print("Nome do cliente: ");
        String cliente = input.nextLine();

        System.out.print("Valor solicitado (0.01 a 500000.00): ");
        double valor = input.nextDouble();
        input.nextLine();
        if (valor <= 0 || valor > 500000.0) {
            System.out.println("Valor fora da faixa permitida. Cadastro cancelado.");
            return;
        }

        System.out.print("Percentual de comissão (ex.: 0.02 para 2%): ");
        double comissao = input.nextDouble();
        input.nextLine();

        System.out.print("Contrato já pago? (S/N): ");
        boolean pago = input.next().equalsIgnoreCase("S");
        input.nextLine();

        CategoriaCredito[] categorias = CategoriaCredito.values();
        System.out.println("Categorias disponíveis:");
        for (int i = 0; i < categorias.length; i++) {
            System.out.printf("%d - %s%n", i + 1, categorias[i]);
        }
        System.out.print("Escolha a categoria: ");
        int catOp = input.nextInt();
        input.nextLine();
        if (catOp < 1 || catOp > categorias.length) {
            System.out.println("Categoria inválida. Cadastro cancelado.");
            return;
        }
        CategoriaCredito categoria = categorias[catOp - 1];

        if (tipo == 1) {
            System.out.print("Score de crédito (ex.: 720): ");
            int score = input.nextInt();
            input.nextLine();
            DossiePessoaFisica pf = new DossiePessoaFisica(
                    codigo, cliente, valor, comissao, pago, categoria, score);
            pf.registrarOcorrencia("Dossiê PF cadastrado na Mesa de Crédito.");
            carteira.add(pf);
            avaliaveis.add(pf);
            System.out.println("Cadastrado: " + pf.gerarResumo());
        } else {
            System.out.print("Faturamento anual (ex.: 600000.00): ");
            double faturamento = input.nextDouble();
            input.nextLine();
            DossiePessoaJuridica pj = new DossiePessoaJuridica(
                    codigo, cliente, valor, comissao, pago, categoria, faturamento);
            pj.registrarOcorrencia("Dossiê PJ cadastrado na Mesa de Crédito.");
            carteira.add(pj);
            avaliaveis.add(pj);
            System.out.println("Cadastrado: " + pj.gerarResumo());
        }
    }

    private static void listarDossies(List<DossieSolicitacaoCredito> carteira) {
        if (carteira.isEmpty()) {
            System.out.println("Nenhum dossiê cadastrado.");
            return;
        }
        for (DossieSolicitacaoCredito d : carteira) {
            System.out.printf("[%s] %s%n", classificarPrioridade(d), d.gerarResumo());
        }
    }

    private static void confirmarDesembolso(
            Scanner input,
            List<DossieSolicitacaoCredito> carteira,
            PersistenciaJsonService persistencia) {
        if (carteira.isEmpty()) {
            System.out.println("Nenhum dossiê cadastrado.");
            return;
        }

        System.out.print("Digite o número do dossiê para desembolsar: ");
        String busca = ValidadorDossieUtil.normalizarCodigo(input.nextLine());
        DossieSolicitacaoCredito alvo = buscarPorCodigo(carteira, busca);
        if (alvo == null) {
            System.out.println("Dossiê não localizado.");
            return;
        }

        try {
            alvo.confirmarDesembolso();
            System.out.println("Desembolso confirmado com sucesso!");
            System.out.println(alvo.gerarResumo());
            persistencia.registrarHistorico("SUCESSO - Desembolso do dossiê " + alvo.getNumeroDossie());
        } catch (OperacaoCreditoException e) {
            System.out.println("Regra de negócio bloqueou a operação: " + e.getMessage());
            registrarHistoricoSeguro(persistencia, "BLOQUEIO - " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Erro ao gravar histórico em arquivo: " + e.getMessage());
        } finally {
            tentativasOperacao++;
            System.out.println("Total de tentativas de desembolso na sessão: " + tentativasOperacao);
        }
    }

    private static void alterarValor(Scanner input, List<DossieSolicitacaoCredito> carteira) {
        if (carteira.isEmpty()) {
            System.out.println("Nenhum dossiê cadastrado.");
            return;
        }
        System.out.print("Digite o número do dossiê: ");
        String busca = ValidadorDossieUtil.normalizarCodigo(input.nextLine());
        DossieSolicitacaoCredito alvo = buscarPorCodigo(carteira, busca);
        if (alvo == null) {
            System.out.println("Dossiê não localizado.");
            return;
        }

        System.out.printf("Valor atual: R$ %.2f | Informe o novo valor: ", alvo.getValorSolicitado());
        double novoValor = input.nextDouble();
        input.nextLine();

        boolean alterado = alvo.setValorSolicitado(novoValor);
        if (alterado) {
            alvo.registrarOcorrencia("Valor alterado para R$ " + novoValor);
            System.out.printf("Valor atualizado com sucesso para R$ %.2f.%n", alvo.getValorSolicitado());
        } else {
            System.out.printf("Alteração recusada (faixa válida: 0.01 a 500000.00). Valor mantido em R$ %.2f.%n",
                    alvo.getValorSolicitado());
        }
    }

    private static void localizarNoArquivo(Scanner input, ArquivoMesas arquivoMesas) {
        arquivoMesas.exibirMapa();
        System.out.print("Digite o código para busca binária: ");
        String codigo = input.nextLine();
        System.out.println(arquivoMesas.localizarDossie(codigo));
    }

    private static void salvarJson(
            List<DossieSolicitacaoCredito> carteira,
            PersistenciaJsonService persistencia) {
        try {
            persistencia.salvarCarteiraJson(carteira);
            System.out.println("Carteira salva em carteira_dossies.json com sucesso!");
        } catch (IOException e) {
            System.out.println("Erro ao salvar JSON: " + e.getMessage());
        }
    }

    private static void carregarJson(
            List<DossieSolicitacaoCredito> carteira,
            List<AvalDesembolso> avaliaveis,
            PersistenciaJsonService persistencia) {
        try {
            List<DossieSolicitacaoCredito> carregados = persistencia.carregarCarteiraJson();
            carteira.clear();
            carteira.addAll(carregados);

            avaliaveis.clear();
            for (DossieSolicitacaoCredito d : carteira) {
                if (d instanceof AvalDesembolso a) {
                    avaliaveis.add(a);
                }
            }
            System.out.printf("Carregamento concluído: %d dossiê(s) recuperado(s) do JSON.%n", carteira.size());
        } catch (IOException e) {
            System.out.println("Erro ao carregar JSON: " + e.getMessage());
        }
    }

    private static void exibirResumo(List<DossieSolicitacaoCredito> carteira) {
        if (carteira.isEmpty()) {
            System.out.println("Nenhum dossiê cadastrado para resumir.");
            return;
        }

        int totalPF = 0;
        int totalPJ = 0;
        int alta = 0;
        int media = 0;
        int baixa = 0;
        double totalComissoes = 0.0;
        List<String> codigos = new ArrayList<>();

        for (DossieSolicitacaoCredito d : carteira) {
            if (d instanceof DossiePessoaFisica) {
                totalPF++;
            } else if (d instanceof DossiePessoaJuridica) {
                totalPJ++;
            }
            totalComissoes += d.calcularComissao();
            codigos.add(d.getNumeroDossie());

            switch (classificarPrioridade(d)) {
                case "ALTA" -> alta++;
                case "MÉDIA" -> media++;
                default -> baixa++;
            }
        }

        ResumoCarteira resumo = new ResumoCarteira(carteira.size(), totalPF, totalPJ, totalComissoes);
        System.out.println(resumo.formatarResumo());

        System.out.println("Quantidade por categoria:");
        for (CategoriaCredito c : CategoriaCredito.values()) {
            System.out.printf("  - %-12s: %d%n", c, contarPorCategoria(carteira, c));
        }

        System.out.printf("Prioridade (Ex. 3) -> ALTA: %d | MÉDIA: %d | BAIXA: %d%n", alta, media, baixa);

        Collections.sort(codigos);
        System.out.println("Códigos ordenados (Collections.sort): " + codigos);
    }

    private static int contarPorCategoria(
            List<DossieSolicitacaoCredito> carteira,
            CategoriaCredito categoria) {
        int contador = 0;
        for (DossieSolicitacaoCredito d : carteira) {
            if (d.getCategoria() == categoria) {
                contador++;
            }
        }
        return contador;
    }

    private static String classificarPrioridade(DossieSolicitacaoCredito d) {
        double comissaoPotencial = d.getValorSolicitado() * d.getPercComissao();
        if (d.getValorSolicitado() >= 50000.0 && comissaoPotencial >= 1000.0) {
            return "ALTA";
        } else if (d.getValorSolicitado() >= 15000.0 || comissaoPotencial >= 300.0) {
            return "MÉDIA";
        } else {
            return "BAIXA";
        }
    }

    private static void executarFiltros(Scanner input, List<DossieSolicitacaoCredito> carteira) {
        if (carteira.isEmpty()) {
            System.out.println("Nenhum dossiê cadastrado para filtrar.");
            return;
        }
        System.out.println("1 - Valor >= R$ 20.000,00");
        System.out.println("2 - Contratos ainda NÃO desembolsados");
        System.out.println("3 - Categoria CONSIGNADO");
        System.out.print("Escolha o filtro (lambda): ");
        int op = input.nextInt();
        input.nextLine();

        FiltroDossie criterio;
        switch (op) {
            case 1:
                criterio = d -> d.getValorSolicitado() >= 20000.0;
                break;
            case 2:
                criterio = d -> !d.isContratoPago();
                break;
            case 3:
                criterio = d -> d.getCategoria() == CategoriaCredito.CONSIGNADO;
                break;
            default:
                System.out.println("Filtro inválido.");
                return;
        }

        List<DossieSolicitacaoCredito> filtrados = filtrarDossies(carteira, criterio);
        if (filtrados.isEmpty()) {
            System.out.println("Nenhum dossiê atendeu ao critério.");
            return;
        }
        for (DossieSolicitacaoCredito d : filtrados) {
            System.out.println(d.gerarResumo());
        }
    }

    private static List<DossieSolicitacaoCredito> filtrarDossies(
            List<DossieSolicitacaoCredito> carteira,
            FiltroDossie criterio) {
        List<DossieSolicitacaoCredito> resultado = new ArrayList<>();
        for (DossieSolicitacaoCredito d : carteira) {
            if (criterio.testar(d)) {
                resultado.add(d);
            }
        }
        return resultado;
    }

    private static void exibirDestaque(List<DossieSolicitacaoCredito> carteira) {
        if (carteira.isEmpty()) {
            System.out.println("Nenhum dossiê cadastrado para destaque.");
            return;
        }
        DossieSolicitacaoCredito maior = carteira.get(0);
        for (DossieSolicitacaoCredito d : carteira) {
            if (d.getValorSolicitado() > maior.getValorSolicitado()) {
                maior = d;
            }
        }
        DestaqueDossie destaque = new DestaqueDossie(maior, "Maior valor solicitado na carteira.");
        System.out.println(destaque.formatarDestaque());
    }

    private static void executarTesteLote() {
        String[] lote = {
                "  dos-1001 ; Ana Silva ; 15000.00 ; CONSIGNADO",
                "emp-2002 ; Tech Ltda ; 80000.00 ; CAPITAL_GIRO",
                "123-ABCD ; Erro Formato ; 5000.00 ; PESSOAL",
                "dos-10 ; Curto Demais ; 3000.00 ; IMOBILIARIO",
                "   ",
                "DOS-1005 ; Sem Quarto Campo ; 12000.00"
        };
        System.out.println("--- Processamento do lote (Ex. 4 e 5) ---");
        ValidadorDossieUtil.processarLote(lote);

        String[] codigos = {"dos-1001", "EMP-2002", "123-ABCD", "dos-10"};
        boolean[] validacoes = ValidadorDossieUtil.validarCodigo(codigos);
        System.out.println("Sobrecarga validarCodigo(String[]): " + Arrays.toString(validacoes));
    }

    private static void avaliarElegibilidadePolimorfica(List<AvalDesembolso> avaliaveis) {
        // 3ª implementação da interface usando lambda (Ex. 8)
        AvalDesembolso metaMinimaCarteira = () -> avaliaveis.size() >= 2;

        List<AvalDesembolso> todos = new ArrayList<>(avaliaveis);
        todos.add(metaMinimaCarteira);

        System.out.println("--- Avaliação via interface AvalDesembolso (sem checagem de tipo) ---");
        int idx = 1;
        for (AvalDesembolso item : todos) {
            String origem = (idx <= avaliaveis.size()) ? "Dossiê #" + idx : "Regra lambda (meta >= 2)";
            System.out.printf("%s -> Elegível? %s%n", origem, item.verificarElegibilidade() ? "SIM" : "NÃO");
            idx++;
        }
    }

    private static DossieSolicitacaoCredito buscarPorCodigo(
            List<DossieSolicitacaoCredito> carteira,
            String codigoNormalizado) {
        for (DossieSolicitacaoCredito d : carteira) {
            if (d.getNumeroDossie().equalsIgnoreCase(codigoNormalizado)) {
                return d;
            }
        }
        return null;
    }

    private static void registrarHistoricoSeguro(PersistenciaJsonService persistencia, String mensagem) {
        try {
            persistencia.registrarHistorico(mensagem);
        } catch (IOException e) {
            System.out.println("Falha ao gravar histórico: " + e.getMessage());
        }
    }
}