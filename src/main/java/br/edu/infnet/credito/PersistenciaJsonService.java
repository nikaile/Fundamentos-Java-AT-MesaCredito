package br.edu.infnet.credito;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PersistenciaJsonService {
    private static final String ARQUIVO_JSON = "carteira_dossies.json";
    private static final String ARQUIVO_HISTORICO = "historico_operacoes.txt";
    private final ObjectMapper mapper;

    public PersistenciaJsonService() {
        this.mapper = new ObjectMapper();
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void salvarCarteiraJson(List<DossieSolicitacaoCredito> dossies) throws IOException {
        mapper.writerFor(new TypeReference<List<DossieSolicitacaoCredito>>() {})
                .writeValue(new File(ARQUIVO_JSON), dossies);
    }

    public List<DossieSolicitacaoCredito> carregarCarteiraJson() throws IOException {
        File arquivo = new File(ARQUIVO_JSON);
        if (!arquivo.exists()) {
            return new ArrayList<>();
        }
        return mapper.readValue(arquivo, new TypeReference<List<DossieSolicitacaoCredito>>() {});
    }

    public void registrarHistorico(String mensagem) throws IOException {
        String dataHora = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(ARQUIVO_HISTORICO, StandardCharsets.UTF_8, true))) {
            writer.write("[" + dataHora + "] " + mensagem);
            writer.newLine();
        }
    }
}