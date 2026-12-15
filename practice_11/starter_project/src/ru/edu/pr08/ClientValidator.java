package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;

public class ClientValidator {
    public static final int MAX_ADDRESS_LENGTH = 200;

    // Вариант 9 (Часть Б): возвращает длину адреса или -1, если адрес null
    public int addAddressLength(String address) {
        if (address == null) {
            return -1;
        }
        return address.length();
    }

    public List<String> validate(ClientDraft d) {
        List<String> errors = new ArrayList<>();
        if (d == null) {
            errors.add("запись клиента равна null");
            return errors;
        }

        // ИНН: 10 или 12 цифр
        String inn = d.inn();
        if (inn == null || inn.isEmpty()) {
            errors.add("ИНН пуст");
        } else {
            boolean digitsOnly = true;
            for (int i = 0; i < inn.length(); i++) {
                if (!Character.isDigit(inn.charAt(i))) {
                    digitsOnly = false;
                    break;
                }
            }
            if (!digitsOnly) {
                errors.add("ИНН должен содержать только цифры");
            } else if (inn.length() != 10 && inn.length() != 12) {
                errors.add("ИНН должен содержать 10 или 12 цифр");
            }
        }

        if (d.name() == null || d.name().isBlank()) {
            errors.add("наименование пусто");
        }

        String email = d.email();
        if (email == null || email.isEmpty()) {
            errors.add("email пуст");
        } else {
            int firstAt = email.indexOf('@');
            int lastAt = email.lastIndexOf('@');
            if (firstAt < 0) {
                errors.add("email должен содержать @");
            } else if (firstAt != lastAt) {
                errors.add("email должен содержать ровно один @");
            } else if (firstAt == 0) {
                errors.add("email: пустая левая часть");
            } else if (firstAt == email.length() - 1) {
                errors.add("email: пустая правая часть");
            }
        }

        // Вариант 9 (Часть А): обязательное поле address (непустая строка до 200 символов)
        int addrLen = addAddressLength(d.address());
        if (addrLen < 0 || d.address().isBlank()) {
            errors.add("адрес не должен быть пустым");
        } else if (addrLen > MAX_ADDRESS_LENGTH) {
            errors.add("адрес превышает 200 символов (длина " + addrLen + ")");
        }

        return errors;
    }
}
