package br.edu.infnet.credito;

public class ValidadorDossieUtil {
    public static String[] separarCampos(String linha) {
        if (linha == null || linha.isBlank()) {
            return null;
        }
        String[] campos = linha.split(";", -1);
        if (campos.length != 4) {
            return null;
        }
        return campos;
    }

    public static String normalizarCodigo(String codigoBruto) {
        if (codigoBruto == null) {
            return "";
        }
        return codigoBruto.trim().replace("-", "").toUpperCase();
    }

    public static boolean validarCodigo(String codigo) {
        String normalizado = normalizarCodigo(codigo);
        if (normalizado.length() != 7) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (!Character.isLetter((normalizado.charAt(i)))) {
                return false;
            }
        }
        for (int i = 3; i < 7; i++) {
            if (!Character.isDigit(normalizado.charAt(i))) {
                return false;
            }
        }
        return true;

    }

    public static boolean[] validarCodigo(String[] codigos) {
        boolean[] resultados = new boolean[codigos.length];
        for (int i = 0; i < codigos.length; i++) {
            resultados[i] = validarCodigo(codigos[i]);
        }
        return resultados;
    }

    public static void processarLote(String[] linhas) {
        for (String linha : linhas) {
            String[] campos = separarCampos(linha);
            if (campos == null) {
                System.out.printf("Linha inválida (vazia ou fora de 4 campos): [%s]%n", linha);
                continue;
            }
            String codigoNormalizado = normalizarCodigo(campos[0]);
            boolean valido = validarCodigo(campos[0]);
            System.out.printf("Código: %-8s | Cliente: %-18s | Valor: %-9s | Categoria: %-12s | Status: %s%n",
                    codigoNormalizado,
                    campos[1].trim(),
                    campos[2].trim(),
                    campos[3].trim(),
                    valido ? "VÁLIDO" : "INVÁLIDO");
        }
    }

}
