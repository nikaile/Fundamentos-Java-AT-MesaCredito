package br.edu.infnet.credito;

public class DossiePessoaJuridica extends DossieSolicitacaoCredito implements AvalDesembolso {
    private double faturamentoAnual;

    // Reservado para Leitura do jackson (Json)
    public DossiePessoaJuridica() {
        super();
    }

    public DossiePessoaJuridica(
            String numeroDossie,
            String nomeCliente,
            double valorSolicitado,
            double percComissao,
            boolean contratoPago,
            CategoriaCredito categoria,
            double faturamentoAnual) {
        super(numeroDossie, nomeCliente, valorSolicitado, percComissao, contratoPago, categoria);
        this.faturamentoAnual = faturamentoAnual;
    }

    public double getFaturamentoAnual() {
        return faturamentoAnual;
    }

    public void setFaturamentoAnual(double faturamentoAnual) {
        this.faturamentoAnual = faturamentoAnual;
    }

    @Override
    public int calcularPrazoMaximoDias() {
        return faturamentoAnual >= 500000.0 ? 60 : 45;
    }

    @Override
    public boolean verificarElegibilidade() {
        return !isContratoPago() && faturamentoAnual >= 120000.0 && getValorSolicitado() <= faturamentoAnual * 0.40;
    }

    @Override
    public String gerarResumo() {
        return super.gerarResumo() + String.format(
                " | Tipo: PJ | Faturamento Anual: R$ %.2f | Prazo máx.: %d dias | Elegível: %s",
                faturamentoAnual,
                calcularPrazoMaximoDias(),
                verificarElegibilidade() ? "SIM" : "NÃO");
    }

}
