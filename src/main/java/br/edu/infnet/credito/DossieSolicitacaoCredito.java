package br.edu.infnet.credito;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "tipo")
@JsonSubTypes({
        @JsonSubTypes.Type(value = DossiePessoaFisica.class, name = "PF"),
        @JsonSubTypes.Type(value = DossiePessoaJuridica.class, name = "PJ")
})

public abstract class DossieSolicitacaoCredito {
    private String numeroDossie;
    private String nomeCliente;
    private double valorSolicitado;
    private double percComissao;
    private boolean contratoPago;
    private CategoriaCredito categoria;
    private List<String> ocorrencias = new ArrayList<>();

    // Construtor Reservado para Leitura Json
    protected DossieSolicitacaoCredito() {

    }

    // Construtor
    public DossieSolicitacaoCredito(
            String numeroDossie,
            String nomeCliente,
            double valorSolicitado,
            double percComissao,
            boolean contratoPago,
            CategoriaCredito categoria) {
        this.numeroDossie = numeroDossie;
        this.nomeCliente = nomeCliente;
        this.valorSolicitado = valorSolicitado;
        this.percComissao = percComissao;
        this.contratoPago = contratoPago;
        this.categoria = categoria;
    }

    public String getNumeroDossie() {
        return numeroDossie;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public CategoriaCredito getCategoria() {
        return categoria;
    }

    public List<String> getOcorrencias() {
        return ocorrencias;
    }

    public double getValorSolicitado() {
        return valorSolicitado;
    }

    public double getPercComissao() {
        return percComissao;
    }

    public void setNumeroDossie(String numeroDossie) {
        this.numeroDossie = numeroDossie;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public boolean setValorSolicitado(double novoValor) {
        if (novoValor <= 0 || novoValor > 500000.0) {
            return false; // Fora da Faixa preserva o valor antigo e avisa que não alterou
        }
        this.valorSolicitado = novoValor;
        return true;
    }

    public void setPercComissao(double percComissao) {
        this.percComissao = percComissao;
    }

    public boolean isContratoPago() {
        return contratoPago;
    }

    public void setContratoPago(boolean contratoPago) {
        this.contratoPago = contratoPago;
    }

    public void setCategoria(CategoriaCredito categoria) {
        this.categoria = categoria;
    }

    public void setOcorrencias(List<String> ocorrencias) {
        this.ocorrencias = (ocorrencias != null) ? ocorrencias : new ArrayList<>();
    }

    public double calcularComissao() {

        if (contratoPago) {
            return valorSolicitado * percComissao;
        } else {
            return 0.0;
        }

    }

    // Anota eventos na lista de ocorrências do dossiê
    public void registrarOcorrencia(String texto) {
        if (texto != null && !texto.isBlank()) {
            this.ocorrencias.add(texto);

        }
    }

    // Regra que dispara a exceção personalizada
    public void confirmarDesembolso() throws OperacaoCreditoException {
        if (this.contratoPago) {
            throw new OperacaoCreditoException(
                    "Dossiê " + this.numeroDossie + " Recurso já foi desembolsado anteriormente");
        }
        this.contratoPago = true;
        registrarOcorrencia("Contrato desembolsado/Pago.");
    }

    // Devolve o resumo como texto
    public String gerarResumo() {
        String status = contratoPago ? "PAGO" : "NÃO DESEMBOLSADO";
        return String.format(
                "Dossiê: %s | Cliente: %s | Categoria: %s | Valor: R$ %.2f | Status: %s | Comissão: R$ %.2f | Ocorrências: %d",
                numeroDossie, nomeCliente, categoria, valorSolicitado, status, calcularComissao(), ocorrencias.size());
    }

    // Reaproveitar o GerarResumo() sem duplicar texto

    public void exibirResumo() {
        System.out.println(gerarResumo());
    }

    // Regra deixada em aberto para PF e PJ implementarem

    public abstract int calcularPrazoMaximoDias();

}
