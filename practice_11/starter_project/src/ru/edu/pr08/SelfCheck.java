package ru.edu.pr08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void runUnitTests() throws IOException {
        Client demo = new Client("7712345678", "ООО Ромашка", "info@r.ru", "г. Москва, ул. Мира, д. 10");
        System.out.println("DEMO Client record: inn=" + demo.inn()
                + ", name=" + demo.name()
                + ", email=" + demo.email()
                + ", address=" + demo.address());

        ClientCsvParser parser = new ClientCsvParser();
        ClientValidator validator = new ClientValidator();

        ClientDraft d1 = parser.parse("1234567890;Иван;ivan@mail.ru;ул. Ленина, 1", 2);
        check("T01 ClientCsvParser корректная строка (4 поля)",
                d1 != null && "1234567890".equals(d1.inn()) && "ул. Ленина, 1".equals(d1.address()));

        boolean badCount = false;
        try {
            parser.parse("1234567890;Иван;ivan@mail.ru", 3);
        } catch (IllegalArgumentException e) {
            badCount = e.getMessage().contains("ожидается 4 поля");
        }
        check("T02 ClientCsvParser 3 поля вместо 4 -> IAE", badCount);
        check("T03 ClientCsvParser пустая строка -> null", parser.parse("  ", 4) == null);

        check("T04 ClientValidator ИНН 10 цифр",
                validator.validate(new ClientDraft("1234567890", "Иван", "a@b.ru", "Москва")).isEmpty());
        check("T05 ClientValidator ИНН 12 цифр",
                validator.validate(new ClientDraft("123456789012", "ИП", "a@b.ru", "Казань")).isEmpty());
        check("T06 ClientValidator ИНН 11 цифр -> ошибка",
                validator.validate(new ClientDraft("12345678901", "Иван", "a@b.ru", "Москва")).toString().contains("10 или 12"));
        check("T07 ClientValidator ИНН с буквами -> ошибка",
                validator.validate(new ClientDraft("12345abc90", "Иван", "a@b.ru", "Москва")).toString().contains("только цифры"));
        check("T08 ClientValidator email с @ -> ok",
                validator.validate(new ClientDraft("1234567890", "Иван", "a@b.ru", "Москва")).isEmpty());
        check("T09 ClientValidator email без @ -> ошибка",
                validator.validate(new ClientDraft("1234567890", "Иван", "ab.ru", "Москва")).toString().contains("@"));
        check("T10 ClientValidator email пустая левая часть -> ошибка",
                validator.validate(new ClientDraft("1234567890", "Иван", "@b.ru", "Москва")).toString().contains("левая часть"));

        Path tmp = Files.createTempDirectory("pr11_v9_");
        Path fOk = tmp.resolve("ok.csv");
        Files.writeString(fOk,
                "inn;name;email;address\n"
                        + "1111111111;А;a@r.ru;Адрес 1\n"
                        + "2222222222;Б;b@r.ru;Адрес 2\n"
                        + "3333333333;В;c@r.ru;Адрес 3\n", StandardCharsets.UTF_8);
        ImportResult r11 = new ClientImporter(new ClientRepository()).importFile(fOk);
        check("T11 ClientImporter валидный файл -> accepted=3, rejected=0",
                r11.accepted() == 3 && r11.rejected() == 0);

        Path fBad = tmp.resolve("bad.csv");
        Files.writeString(fBad,
                "inn;name;email;address\n"
                        + "1111111111;А;a@r.ru;Адрес 1\n"
                        + "123;Б;b@r.ru;Адрес 2\n"
                        + "2222222222;В;bad;Адрес 3\n", StandardCharsets.UTF_8);
        ImportResult r12 = new ClientImporter(new ClientRepository()).importFile(fBad);
        check("T12 ClientImporter с 2 ошибками -> accepted=1, rejected=2",
                r12.accepted() == 1 && r12.rejected() == 2);

        boolean missingThrown = false;
        try {
            new ClientImporter(new ClientRepository()).importFile(tmp.resolve("nope.csv"));
        } catch (IOException e) {
            missingThrown = true;
        }
        check("T13 ClientImporter отсутствующий файл -> IOException", missingThrown);

        Path fDup = tmp.resolve("dup.csv");
        Files.writeString(fDup,
                "inn;name;email;address\n"
                        + "4444444444;А;a@r.ru;Адрес 1\n\n"
                        + "4444444444;А;a2@r.ru;Адрес 2\n"
                        + "5555555555;Б;b@r.ru;Адрес 3\n", StandardCharsets.UTF_8);
        ImportResult r14 = new ClientImporter(new ClientRepository()).importFile(fDup);
        check("T14 Заголовок пропущен, пустая строка игнорируется", r14.accepted() == 2 && r14.rejected() == 1);
        check("T15 Дубликат ИНН отклонён (R8)", r14.rejected() == 1);
        check("T16 Итого обработано 3 строки без учёта пустой", (r14.accepted() + r14.rejected()) == 3);

        ImportResult r17 = new ImportResult(5, 2, List.of(new ImportError(4, "err")));
        check("T17 ImportResult getters", r17.accepted() == 5 && r17.rejected() == 2);
        check("T18 ImportError формат 'строка N: причина'", "строка 4: err".equals(r17.errors().get(0).toString()));

        // Вариант 9 (Часть А и Часть Б)
        String len200 = "A".repeat(200);
        String len201 = "A".repeat(201);
        check("T19 [V9-A] Граничная длина address: 200 -> valid, 201 -> ошибка",
                validator.validate(new ClientDraft("1234567890", "Тест", "t@r.ru", len200)).isEmpty()
                        && !validator.validate(new ClientDraft("1234567890", "Тест", "t@r.ru", len201)).isEmpty());

        check("T20 [V9-A] Пустой/пробельный/null address отклоняется",
                !validator.validate(new ClientDraft("1234567890", "Тест", "t@r.ru", "")).isEmpty()
                        && !validator.validate(new ClientDraft("1234567890", "Тест", "t@r.ru", "   ")).isEmpty()
                        && !validator.validate(new ClientDraft("1234567890", "Тест", "t@r.ru", null)).isEmpty());

        check("T21 [V9-B] addAddressLength для непустого и пустого адреса",
                validator.addAddressLength("Москва, Арбат 5") == 15
                        && validator.addAddressLength("") == 0);

        check("T22 [V9-B] addAddressLength(null) == -1",
                validator.addAddressLength(null) == -1);
    }

    private static void runCsv(Path csv) {
        System.out.println("\n--- Data-driven check: " + csv + " ---");
        if (!Files.exists(csv)) return;
        try {
            ClientRepository repo = new ClientRepository();
            ImportResult res = new ClientImporter(repo).importFile(csv);
            System.out.println("Итог импорта: accepted=" + res.accepted() + ", rejected=" + res.rejected()
                    + ", stored=" + repo.size());
            for (ImportError err : res.errors()) {
                System.out.println("  ERR -> " + err);
            }
        } catch (IOException e) {
            System.out.println("IO Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {
        runUnitTests();
        System.out.println("\nUNIT TESTS SUMMARY: " + passed + " / " + (passed + failed) + " PASS");
        if (failed > 0) System.exit(1);

        Path csv = Path.of("data", "sample.csv");
        if (!Files.exists(csv)) csv = Path.of("..", "data", "sample.csv");
        runCsv(csv);

        for (String arg : args) {
            if ("--interactive".equals(arg)) {
                ClientImporter imp = new ClientImporter(new ClientRepository());
                Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
                System.out.println("\nИнтерактивный режим (путь к CSV) или 'exit':");
                while (sc.hasNextLine()) {
                    String s = sc.nextLine().trim();
                    if (s.isEmpty() || "exit".equalsIgnoreCase(s)) break;
                    try {
                        ImportResult res = imp.importFile(Path.of(s));
                        System.out.println("accepted=" + res.accepted() + ", rejected=" + res.rejected());
                    } catch (IOException e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        }
    }
}
