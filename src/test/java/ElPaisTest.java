import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Duration;
import java.util.*;

public class ElPaisTest {

    static String RAPID_API_KEY = "f149a5b908msh5d98d688f1feb60p11d2a6jsna6a4f88bcdf7";
    static String RAPID_HOST = "google-translate113.p.rapidapi.com";
    static String ENDPOINT = "https://google-translate113.p.rapidapi.com/api/v1/translator/json";

    public static void run(WebDriver driver) throws Exception {

        driver.manage().window().maximize();
        driver.get("https://elpais.com/");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Accept cookies
        try {
            WebElement acceptBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("didomi-notice-agree-button"))
            );
            acceptBtn.click();
        } catch (Exception ignored) {}

        // Check language
        String pageText = driver.findElement(By.tagName("body")).getText().toLowerCase();
        if (pageText.contains("opinión")) {
            System.out.println("Page is in Spanish");
        }

        // Go to Opinion section
        WebElement opinion = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Opinión']")));
        opinion.click();
        System.out.println("Navigated to opinion section");

        // Scrape first 5 articles
        List<WebElement> titles = driver.findElements(By.xpath("//article//h2//a"));
        int limit = Math.min(5, titles.size());

        List<String> translatedHeaders = new ArrayList<>();

        for (int i = 0; i < limit; i++) {

            List<WebElement> refreshed = driver.findElements(By.xpath("//article//h2//a"));
            WebElement link = refreshed.get(i);

            driver.navigate().to(link.getAttribute("href"));
            Thread.sleep(3000);

            System.out.println("\nARTICLE " + (i + 1));

            // Title
            String title = driver.findElement(By.tagName("h1")).getText();
            String translatedTitle = translateText(title);

            System.out.println("SPANISH TITLE: " + title);
            System.out.println("ENGLISH TITLE: " + translatedTitle);

            translatedHeaders.add(translatedTitle);

            // Content
            List<WebElement> paragraphs = driver.findElements(By.xpath("//article//p"));
            StringBuilder article = new StringBuilder();

            for (WebElement p : paragraphs) {
                article.append(p.getText()).append("\n");
            }

            System.out.println("\nSPANISH CONTENT:\n" + article);

            String translatedContent = translateText(article.toString());
            System.out.println("\nENGLISH CONTENT:\n" + translatedContent);

            // Try image
            try {
                WebElement img = driver.findElement(By.xpath("//article//img"));
                String imgUrl = img.getAttribute("src");

                if (imgUrl != null && imgUrl.startsWith("http")) {
                    BufferedImage image = ImageIO.read(new URL(imgUrl));
                    File file = new File("article_image_" + (i + 1) + ".jpg");
                    ImageIO.write(image, "jpg", file);
                    System.out.println("Downloaded image: " + file.getAbsolutePath());
                }
            } catch (Exception e) {
                System.out.println("No image found for article " + (i + 1));
            }
        }

        // REPEATED WORD LOGIC

        HashMap<String, Integer> wordCount = new HashMap<>();

        for (String header : translatedHeaders) {
            for (String w : header.toLowerCase().split("\\s+")) {
                if (w.length() > 2) {
                    wordCount.put(w, wordCount.getOrDefault(w, 0) + 1);
                }
            }
        }

        System.out.println("Repeated Words more than twice:");
        for (Map.Entry<String, Integer> e : wordCount.entrySet()) {
            if (e.getValue() > 2) {
                System.out.println(e.getKey() + " = " + e.getValue());
            }
        }

        driver.quit();
    }

    //  TRANSLATION FUNCTION

    public static String translateText(String text) {
        try {
            URL url = new URL(ENDPOINT);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("x-rapidapi-key", RAPID_API_KEY);
            conn.setRequestProperty("x-rapidapi-host", RAPID_HOST);
            conn.setDoOutput(true);

            String json = "{ \"from\":\"auto\", \"to\":\"en\", \"json\": { \"text\": \"" +
                    text.replace("\"", "'") + "\" } }";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(json.getBytes());
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            Thread.sleep(600); // avoid rate limit

            String response = sb.toString();

            if (response.contains("response1")) {
                return response.split("\"response1\":\"")[1].split("\"")[0];
            }

            return text;

        } catch (Exception e) {
            System.out.println("Translation error: " + e.getMessage());
            return text;
        }
    }
}
