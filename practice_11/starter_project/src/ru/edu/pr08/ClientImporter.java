package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ClientImporter {
    private final ClientRepository repository;
    private final ClientCsvParser parser = new ClientCsvParser();
    private final ClientValidator validator = new ClientValidator();

    public ClientImporter(ClientRepository repository) {
        this.repository = repository;
    }

    public ImportResult importFile(Path path) throws IOException {
        if (path == null || !Files.exists(path)) {
            throw new IOException("Файл не найден: " + path);
        }

        int accepted = 0;
        int rejected = 0;
        List<ImportError> errors = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            if (br.readLine() == null) {
                return new ImportResult(0, 0, errors);
            }
            int lineNum = 1;
            String line;
            while ((line = br.readLine()) != null) {
                lineNum++;
                if (line.isBlank() || line.trim().startsWith("#")) {
                    continue;
                }
                try {
                    ClientDraft d = parser.parse(line, lineNum);
                    if (d == null) continue;
                    List<String> errs = validator.validate(d);
                    if (!errs.isEmpty()) {
                        rejected++;
                        errors.add(new ImportError(lineNum, String.join("; ", errs)));
                        continue;
                    }
                    if (repository.findByInn(d.inn()) != null) {
                        rejected++;
                        errors.add(new ImportError(lineNum, "дубликат ИНН " + d.inn()));
                        continue;
                    }
                    repository.save(new Client(d.inn(), d.name(), d.email(), d.address()));
                    accepted++;
                } catch (Exception e) {
                    rejected++;
                    errors.add(new ImportError(lineNum, e.getMessage()));
                }
            }
        }
        return new ImportResult(accepted, rejected, errors);
    }
}
