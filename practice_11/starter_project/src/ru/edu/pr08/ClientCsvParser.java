package ru.edu.pr08;

public class ClientCsvParser {
    public ClientDraft parse(String line, int lineNumber) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("ожидается 4 поля (inn;name;email;address), получено " + parts.length);
        }
        for (int i = 0; i < parts.length; i++) {
            if (!parts[i].equals(parts[i].trim())) {
                throw new IllegalArgumentException("пробелы в начале или конце поля " + (i + 1));
            }
        }
        return new ClientDraft(parts[0], parts[1], parts[2], parts[3]);
    }
}
