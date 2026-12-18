package br.edu.infnet.credito;

public record ResumoCarteira(
        int totalDossies,
        int totalPessoaFisica,
        int totalPessoaJuridica,
        double totalComissoes) {
    public String formatarResumo() {
        return String.format(
                "Total de dossiês: %d (PF: %d | PJ: %d) | Total de Comissões: R$ %.2f",
                totalDossies,
                totalPessoaFisica,
                totalPessoaJuridica,
                totalComissoes);
    }

}
