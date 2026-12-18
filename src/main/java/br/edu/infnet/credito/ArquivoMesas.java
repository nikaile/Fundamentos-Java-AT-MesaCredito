package br.edu.infnet.credito;

public class ArquivoMesas {
    // Linha 0 = Setor PF | Linha 1 = Setor PJ (cada linha ordenada)
    private final String[][] mapaMesas = {
            { "DOS1001", "DOS1005", "DOS1012", "DOS1020", "DOS1035" },
            { "EMP2002", "EMP2008", "EMP2015", "EMP2030", "EMP2044" }
    };

    public int buscaBinariaNaLinha(String[] linha, String codigoAlvo) {
        String alvo = ValidadorDossieUtil.normalizarCodigo(codigoAlvo);
        int inicio = 0;
        int fim = linha.length - 1;

        while (inicio <= fim) {
            int meio = (inicio + fim) / 2;
            int comparacao = linha[meio].compareTo(alvo);

            if (comparacao == 0) {
                return meio;
            } else if (comparacao < 0) {
                inicio = meio + 1;
            } else {
                fim = meio - 1;
            }

        }
        return -1;

    }

    public String localizarDossie(String codigoAlvo) {
        String alvo = ValidadorDossieUtil.normalizarCodigo(codigoAlvo);
        for (int setor = 0; setor < mapaMesas.length; setor++) {
            int posicao = buscaBinariaNaLinha(mapaMesas[setor], alvo);
            if (posicao != -1) {
                return String.format("Código %s ENCONTRADO no Setor %d, Posição %d.",
                        alvo, setor, posicao);
            }
        }
        return String.format("Código %s NÃO encontrado na estrutura de mesas.", alvo);
    }

    public void exibirMapa() {
        for (int setor = 0; setor < mapaMesas.length; setor++) {
            System.out.printf("Setor %d: ", setor);
            for (int pos = 0; pos < mapaMesas[setor].length; pos++) {
                System.out.printf("[%d:%s] ", pos, mapaMesas[setor][pos]);
            }
            System.out.println();
        }

    }
}
