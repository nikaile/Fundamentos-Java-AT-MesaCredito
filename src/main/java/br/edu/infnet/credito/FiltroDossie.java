package br.edu.infnet.credito;
@FunctionalInterface
public interface FiltroDossie {
    boolean testar(DossieSolicitacaoCredito dossie);

}
