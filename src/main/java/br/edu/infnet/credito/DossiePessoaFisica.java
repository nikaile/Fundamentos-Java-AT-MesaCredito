package br.edu.infnet.credito;

public class DossiePessoaFisica extends DossieSolicitacaoCredito implements AvalDesembolso {
    private int scoreCredito;

    public DossiePessoaFisica() {
        super();
    }

    public DossiePessoaFisica(
            String numeroDossie,
            String nomeCliente,
            double valorSolicitado,
            double percComissao,
            boolean contratoPago,
            CategoriaCredito categoria,
            int scoreCredito) {
        super(numeroDossie, nomeCliente, valorSolicitado, percComissao, contratoPago, categoria);
        this.scoreCredito = scoreCredito;

    }

    // Getter e Setter do atributo exclusivo (Também usado pelo Jason)
    public int getScoreCredito() {
        return scoreCredito;
    }

    public void setScoreCredito(int scoreCredito) {
        this.scoreCredito = scoreCredito;
    }

    // Cumpre obrigação do método abstract da super class (classe mãe)
    @Override
    public int calcularPrazoMaximoDias() {
        return scoreCredito >= 700 ? 30 : 15;
    }

    // Cumpre contrato da Interface AvalDesembolso
    @Override
    public boolean verificarElegibilidade() {
        return !isContratoPago() && scoreCredito >= 600 && getValorSolicitado() <= 100000.0;
    }

    // Reaproveita o Resumo da SuperClassa(Classe mae) e acrescenta so que é
    // especifico de CPF
    @Override
    public String gerarResumo() {
        return super.gerarResumo() + String.format(
                "| Tipo: PF | Score: %d | Prazo máx. %d dias | Elegível %s",
                scoreCredito,
                calcularPrazoMaximoDias(),
                verificarElegibilidade() ? "SIM" : "NÃO");
    }

}
