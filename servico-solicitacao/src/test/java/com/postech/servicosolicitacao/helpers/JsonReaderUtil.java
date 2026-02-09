package com.postech.servicosolicitacao.helpers;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class JsonReaderUtil {
    private final String basePath;

    public JsonReaderUtil(String basePath) {
        this.basePath = basePath;
    }

    public String readJsonFromFile(String fileName) {
        String path = this.basePath + "/" + fileName;
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                throw new IllegalArgumentException("Arquivo não encontrado: " + path);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler arquivo: " + path, e);
        }
    }
}
