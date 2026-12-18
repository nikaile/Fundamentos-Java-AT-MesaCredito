package br.edu.infnet.credito;

public record DestaqueDossie(
        DossieSolicitacaoCredito dossie,
        String justificativa) {
    public String formatarDestaque() {
        if (dossie == null) {
            return "Nenhum Dossiê selecionado para destaque.";
        }
        String detalheSubtipo = switch (dossie) {
            case DossiePessoaFisica pf -> String.format(
                    "Pessoa Física (Score: %d | Prazo máx.: %d dias)",
                    pf.getScoreCredito(),
                    pf.calcularPrazoMaximoDias());
            case DossiePessoaJuridica pj -> String.format(
                    "Pessoa Jurídica (Faturamento: R$ %.2f | Prazo máx.: %d dias)",
                    pj.getFaturamentoAnual(),
                    pj.calcularPrazoMaximoDias());
            default -> "Tipo não identificado";
        };
        return String.format(
                "DESTAQUE -> %s | %s | Cliente: %s | Valor: R$ %.2f | Motivo: %s",
                dossie.getNumeroDossie(),
                detalheSubtipo,
                dossie.getNomeCliente(),
                dossie.getValorSolicitado(),
                justificativa);
    }

}
