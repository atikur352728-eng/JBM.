import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class JBM {

    private static final String BANGLA_50 =
        "অ আ ই ঈ উ ঊ ঋ এ ঐ ও ঔ ক খ গ ঘ ঙ চ ছ জ ঝ ঞ ট ঠ ড ঢ ণ ত থ দ ধ ন প ফ ব ভ ম য র ল শ ষ স হ ড় ঢ় য় ৎ ং ঃ ঁ";

    private static String getEnglish(boolean shuffle) {
        List<String> letters = new ArrayList<>();

        for (char c = 'A'; c <= 'Z'; c++) {
            letters.add(c + " " + Character.toLowerCase(c));
        }

        if (shuffle) Collections.shuffle(letters);

        return String.join(" ", letters);
    }

    private static String getBangla(boolean shuffle) {
        List<String> list =
            new ArrayList<>(Arrays.asList(BANGLA_50.split(" ")));

        if (shuffle) Collections.shuffle(list);

        return String.join(" ", list);
    }

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        server.createContext("/", exchange -> {

            String html = Files.readString(
                Paths.get("web/index.html"),
                StandardCharsets.UTF_8
            );

            sendHtml(exchange, html);
        });

        server.createContext("/practice", exchange -> {

            String query = exchange.getRequestURI().getRawQuery();
            String mode = "bangla_serial";

            if (query != null) {
                for (String part : query.split("&")) {
                    String[] pair = part.split("=", 2);

                    if (pair.length == 2 &&
                        pair[0].equals("mode")) {
                        mode = URLDecoder.decode(
                            pair[1], StandardCharsets.UTF_8
                        );
                    }
                }
            }

            String text;

            switch (mode) {
                case "bangla_random":
                    text = getBangla(true);
                    break;

                case "eng_serial":
                    text = getEnglish(false);
                    break;

                case "eng_random":
                    text = getEnglish(true);
                    break;

                default:
                    text = getBangla(false);
            }

            String response = """
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta http-equiv="refresh"
                          content="0;url=/?mode=%s&text=%s">
                </head>
                <body></body>
                </html>
                """.formatted(
                    mode,
                    java.net.URLEncoder.encode(
                        text, StandardCharsets.UTF_8
                    )
                );

            sendHtml(exchange, response);
        });

        server.setExecutor(null);
        server.start();

        System.out.println(
            "Server running: http://localhost:8080"
        );
    }

    private static void sendHtml(
        HttpExchange exchange, String html
    ) throws IOException {

        byte[] response =
            html.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "text/html; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, response.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response);
        }
    }
}