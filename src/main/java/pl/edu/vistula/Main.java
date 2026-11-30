package pl.edu.vistula;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final String NBP_URL =
            "https://ewib.nbp.pl/plewibnra?dokNazwa=plewibnra.txt";

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.print("Enter a three-digit bank code: ");
            String code = scanner.nextLine().trim();

            if (!code.matches("[0-9]{3}")) {
                System.out.println("Invalid bank code.");
                return;
            }

            try {
                Map<String, String> banks = loadBanks();
                String bankName = findBank(banks, code);

                if (bankName != null) {
                    System.out.println("Bank code: " + code);
                    System.out.println("Bank name: " + bankName);
                } else {
                    System.out.println("Bank not found.");
                }

            } catch (IOException e) {
                System.out.println("Unable to load bank data: "
                        + e.getMessage());
            }
        }
    }

    private static Map<String, String> loadBanks()
            throws IOException {

        Map<String, String> banks = new HashMap<>();

        var connection = URI.create(NBP_URL)
                .toURL().openConnection();

        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        connection.getInputStream(),
                        Charset.forName("IBM852")))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] fields = line.split("[;\\t]+");

                if (fields.length < 2) {
                    continue;
                }

                String bankNumber = fields[0].trim();
                String bankName = fields[1].trim();

                if (bankNumber.matches("[0-9]{3,}")
                        && !bankName.isEmpty()) {

                    String shortCode = bankNumber.substring(0, 3);

                    banks.putIfAbsent(shortCode, bankName);
                }
            }
        }

        return banks;
    }

    private static String findBank(
            Map<String, String> banks, String code) {

        return banks.get(code);
    }
}
