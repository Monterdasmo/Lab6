import java.util.*;

public class TranslatorApp {

    // Клас-перекладач: HashMap<String, String>, додавання пар, переклад фрази
    static class EnglishUkrainianTranslator {
        private final Map<String, String> dict = new HashMap<>();

        public void addPair(String en, String ua) {
            if (en == null || ua == null) return;
            en = normalizeWord(en);
            ua = ua.trim();
            if (!en.isEmpty() && !ua.isEmpty()) dict.put(en, ua);
        }

        public String translatePhrase(String phrase) {
            if (phrase == null || phrase.isBlank()) return "";

            // Переклад по токенах, збереження розділових знаків
            StringBuilder out = new StringBuilder();
            StringBuilder token = new StringBuilder();

            for (int i = 0; i < phrase.length(); i++) {
                char ch = phrase.charAt(i);

                if (Character.isLetter(ch) || ch == '\'' || ch == '-') {
                    token.append(ch);
                } else {
                    // завершуємо слово
                    flushToken(out, token);
                    // додаємо символ (пробіл/кома/крапка/тощо)
                    out.append(ch);
                }
            }
            flushToken(out, token);

            return out.toString();
        }

        private void flushToken(StringBuilder out, StringBuilder token) {
            if (token.length() == 0) return;
            String original = token.toString();
            String key = normalizeWord(original);

            // Якщо нема в словнику — залишаємо слово як є
            String translated = dict.getOrDefault(key, original);

            // Невелике збереження великої літери на початку слова
            if (!translated.isEmpty() && Character.isUpperCase(original.charAt(0))) {
                translated = capitalize(translated);
            }

            out.append(translated);
            token.setLength(0);
        }

        private String normalizeWord(String w) {
            return w.trim().toLowerCase(Locale.ROOT);
        }

        private String capitalize(String s) {
            if (s.isEmpty()) return s;
            return Character.toUpperCase(s.charAt(0)) + s.substring(1);
        }

        public void printDictionary() {
            if (dict.isEmpty()) {
                System.out.println("(Словник порожній)");
                return;
            }
            dict.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(e -> System.out.println(e.getKey() + " -> " + e.getValue()));
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        EnglishUkrainianTranslator tr = new EnglishUkrainianTranslator();

        // Приклад стартового словника (можете прибрати/розширити)
        tr.addPair("hello", "привіт");
        tr.addPair("world", "світ");
        tr.addPair("my", "мій");
        tr.addPair("name", "ім'я");
        tr.addPair("is", "є");
        tr.addPair("i", "я");
        tr.addPair("love", "люблю");
        tr.addPair("java", "джаву");

        while (true) {
            System.out.println("\n=== Перекладач EN -> UA (HashMap) ===");
            System.out.println("1. Додати пару слів (en -> ua)");
            System.out.println("2. Показати словник");
            System.out.println("3. Перекласти фразу");
            System.out.println("0. Вихід");
            System.out.print("Ваш вибір: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    System.out.print("English word: ");
                    String en = sc.nextLine();
                    System.out.print("Український переклад: ");
                    String ua = sc.nextLine();
                    tr.addPair(en, ua);
                    System.out.println("Додано/оновлено.");
                }
                case "2" -> tr.printDictionary();
                case "3" -> {
                    System.out.print("Введіть англійську фразу: ");
                    String phrase = sc.nextLine();
                    System.out.println("Переклад: " + tr.translatePhrase(phrase));
                }
                case "0" -> {
                    System.out.println("До побачення!");
                    return;
                }
                default -> System.out.println("Невірний пункт меню.");
            }
        }
    }
}
