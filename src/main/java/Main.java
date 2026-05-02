import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Main {
    private static final BlockingQueue<String> queueA = new ArrayBlockingQueue<>(100);
    private static final BlockingQueue<String> queueB = new ArrayBlockingQueue<>(100);
    private static final BlockingQueue<String> queueC = new ArrayBlockingQueue<>(100);

    private static final String POISON_PILL = "POISON_PILL";

    private static volatile String maxAText = "";
    private static volatile String maxBText = "";
    private static volatile String maxCText = "";
    private static volatile int maxACount = 0;
    private static volatile int maxBCount = 0;
    private static volatile int maxCCount = 0;

    public static void main(String[] args) {
        Thread generatorThread = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                String text = generateText("abc", 100000);
                try {
                    queueA.put(text);
                    queueB.put(text);
                    queueC.put(text);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            sendPoisonPill();
        });

        // Анализатор для символа 'a'
        Thread analyzerA = new Thread(() -> {
            while (true) {
                try {
                    String text = queueA.take();
                    if (text.equals(POISON_PILL)) break;

                    int count = countChar(text, 'a');
                    if (count > maxACount) {
                        maxACount = count;
                        maxAText = text;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("Анализатор 'a' завершил работу");
        });

        // Анализатор для символа 'b'
        Thread analyzerB = new Thread(() -> {
            while (true) {
                try {
                    String text = queueB.take();
                    if (text.equals(POISON_PILL)) break;

                    int count = countChar(text, 'b');
                    if (count > maxBCount) {
                        maxBCount = count;
                        maxBText = text;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("Анализатор 'b' завершил работу");
        });

        // Анализатор для символа 'c'
        Thread analyzerC = new Thread(() -> {
            while (true) {
                try {
                    String text = queueC.take();
                    if (text.equals(POISON_PILL)) break;

                    int count = countChar(text, 'c');
                    if (count > maxCCount) {
                        maxCCount = count;
                        maxCText = text;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("Анализатор 'c' завершил работу");
        });

        // Запускаем все потоки
        generatorThread.start();
        analyzerA.start();
        analyzerB.start();
        analyzerC.start();

        // Ждём завершения всех потоков
        try {
            generatorThread.join();
            analyzerA.join();
            analyzerB.join();
            analyzerC.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Выводим результаты
        System.out.println("\n=== РЕЗУЛЬТАТЫ АНАЛИЗА ===");
        System.out.println("Максимальное количество 'a': " + maxACount);
        System.out.println("Текст с максимальным 'a': " + maxAText.substring(0, Math.min(100, maxAText.length())) + "...");
        System.out.println("Максимальное количество 'b': " + maxBCount);
        System.out.println("Текст с максимальным 'b': " + maxBText.substring(0, Math.min(100, maxBText.length())) + "...");
        System.out.println("Максимальное количество 'c': " + maxCCount);
        System.out.println("Текст с максимальным 'c': " + maxCText.substring(0, Math.min(100, maxCText.length())) + "...");
    }

    private static void sendPoisonPill() {
        try {
            queueA.put(POISON_PILL);
            queueB.put(POISON_PILL);
            queueC.put(POISON_PILL);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static int countChar(String text, char target) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == target) {
                count++;
            }
        }
        return count;
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }
}