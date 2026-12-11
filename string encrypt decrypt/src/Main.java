import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

/**
 * String Encryption/Decryption.
 * Шифры: CAESAR, VIGENERE, ATBASH, XOR (результат XOR в hex).
 *
 * Запуск:
 *   java Main                -> интерактивное меню
 *   java Main input.txt      -> режим файла (4 строки: шифр, режим, ключ, текст)
 */
public class Main {

    // ---------- 1. Точка входа ----------
    public static void main(String[] args) {
        if (args.length > 0) {
            runFromFile(args[0]);
        } else {
            runInteractive();
        }
    }

    // ---------- 2. Режим файла ----------
    static void runFromFile(String path) {
        try {
            List<String> lines = readFileLines(path);
            String cipher = lines.size() > 0 ? lines.get(0) : "";
            String mode   = lines.size() > 1 ? lines.get(1) : "";
            String key    = lines.size() > 2 ? lines.get(2) : "";
            String text   = lines.size() > 3 ? lines.get(3) : "";
            System.out.println(process(cipher, mode, key, text));
        } catch (IOException e) {
            System.out.println("ERROR: cannot read file " + path);
        }
    }

    // ---------- 3. Интерактивный режим ----------
    static void runInteractive() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            if (choice.equals("0")) {
                System.out.println("Bye!");
                return;
            }
            String cipher = cipherFromChoice(choice);
            if (cipher == null) {
                System.out.println("ERROR: wrong menu item\n");
                continue;
            }
            System.out.print("Mode (ENCRYPT/DECRYPT): ");
            String mode = sc.nextLine();
            String key = "";
            if (!cipher.equals("ATBASH")) {
                System.out.print("Key: ");
                key = sc.nextLine();
            }
            System.out.print("Text: ");
            String text = sc.nextLine();
            System.out.println("Result: " + process(cipher, mode, key, text) + "\n");
        }
    }

    // ---------- 4. Меню ----------
    static void printMenu() {
        System.out.println("=== String Encryption/Decryption ===");
        System.out.println("1. Caesar");
        System.out.println("2. Vigenere");
        System.out.println("3. Atbash");
        System.out.println("4. XOR (hex)");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    // ---------- 5. Выбор шифра по пункту меню ----------
    static String cipherFromChoice(String choice) {
        switch (choice) {
            case "1": return "CAESAR";
            case "2": return "VIGENERE";
            case "3": return "ATBASH";
            case "4": return "XOR";
            default:  return null;
        }
    }

    // ---------- 6. Главный диспетчер ----------
    static String process(String cipher, String mode, String key, String text) {
        cipher = cipher.trim().toUpperCase();
        mode = mode.trim().toUpperCase();

        if (!mode.equals("ENCRYPT") && !mode.equals("DECRYPT")) {
            return "ERROR: mode must be ENCRYPT or DECRYPT";
        }
        boolean encrypt = mode.equals("ENCRYPT");

        switch (cipher) {
            case "CAESAR":
                if (!isInteger(key)) return "ERROR: key must be an integer";
                int shift = Integer.parseInt(key.trim());
                return caesar(text, encrypt ? shift : -shift);
            case "VIGENERE":
                if (!isValidLetterKey(key)) return "ERROR: key must contain letters only";
                return vigenere(text, key, encrypt);
            case "ATBASH":
                return atbash(text);
            case "XOR":
                if (key.isEmpty()) return "ERROR: key must not be empty";
                return encrypt ? xorEncrypt(text, key) : xorDecrypt(text, key);
            default:
                return "ERROR: unknown cipher";
        }
    }

    // ---------- 7. Шифр Цезаря (сдвиг; для расшифровки сдвиг отрицательный) ----------
    static String caesar(String text, int shift) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            sb.append(shiftLetter(c, shift));
        }
        return sb.toString();
    }

    // ---------- 8. Сдвиг одной буквы (небуквы не меняются) ----------
    static char shiftLetter(char c, int shift) {
        if (c >= 'a' && c <= 'z') {
            return (char) ('a' + Math.floorMod(c - 'a' + shift, 26));
        }
        if (c >= 'A' && c <= 'Z') {
            return (char) ('A' + Math.floorMod(c - 'A' + shift, 26));
        }
        return c;
    }

    // ---------- 9. Шифр Виженера (ключ двигается только на буквах) ----------
    static String vigenere(String text, String key, boolean encrypt) {
        String k = key.trim().toUpperCase();
        StringBuilder sb = new StringBuilder();
        int j = 0;
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c) && c < 128) {
                int shift = k.charAt(j % k.length()) - 'A';
                sb.append(shiftLetter(c, encrypt ? shift : -shift));
                j++;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // ---------- 10. Atbash (A<->Z, B<->Y ...); шифрование = расшифровка ----------
    static String atbash(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= 'a' && c <= 'z') sb.append((char) ('z' - (c - 'a')));
            else if (c >= 'A' && c <= 'Z') sb.append((char) ('Z' - (c - 'A')));
            else sb.append(c);
        }
        return sb.toString();
    }

    // ---------- 11. XOR-шифрование: текст -> байты -> XOR с ключом -> hex ----------
    static String xorEncrypt(String text, String key) {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        return toHex(xorBytes(data, key.getBytes(StandardCharsets.UTF_8)));
    }

    // ---------- 12. XOR-расшифровка: hex -> байты -> XOR с ключом -> текст ----------
    static String xorDecrypt(String hex, String key) {
        byte[] data = fromHex(hex.trim());
        if (data == null) return "ERROR: invalid hex string";
        return new String(xorBytes(data, key.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
    }

    // ---------- 13. Побайтовый XOR с циклическим ключом ----------
    static byte[] xorBytes(byte[] data, byte[] key) {
        byte[] result = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = (byte) (data[i] ^ key[i % key.length]);
        }
        return result;
    }

    // ---------- 14. Байты -> hex ----------
    static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    // ---------- 15. hex -> байты (null, если строка некорректна) ----------
    static byte[] fromHex(String hex) {
        if (hex.length() % 2 != 0) return null;
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            int hi = Character.digit(hex.charAt(2 * i), 16);
            int lo = Character.digit(hex.charAt(2 * i + 1), 16);
            if (hi < 0 || lo < 0) return null;
            out[i] = (byte) (hi * 16 + lo);
        }
        return out;
    }

    // ---------- 16. Проверка: целое число ----------
    static boolean isInteger(String s) {
        try {
            Integer.parseInt(s.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // ---------- 17. Проверка ключа Виженера: только латинские буквы ----------
    static boolean isValidLetterKey(String key) {
        String k = key.trim();
        if (k.isEmpty()) return false;
        for (char c : k.toCharArray()) {
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'))) return false;
        }
        return true;
    }

    // ---------- 18. Чтение файла построчно ----------
    static List<String> readFileLines(String path) throws IOException {
        return Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8);
    }
}
