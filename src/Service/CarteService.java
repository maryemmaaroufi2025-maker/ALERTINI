package Service;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public final class CarteService {
    private static int port = -1;
    private static final Map<String, byte[]> CACHE_TUILES = new ConcurrentHashMap<>();
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private CarteService() {}

    private static synchronized void demarrerServeurSiNecessaire() {
        if (port != -1) return;
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/Carte_ALERTINI_OSM.html", CarteService::servirHtml);
            server.createContext("/tiles/", CarteService::servirTuile);
            server.setExecutor(Executors.newCachedThreadPool(r -> {
                Thread t = new Thread(r, "alertini-carte-http");
                t.setDaemon(true);
                return t;
            }));
            server.start();
            port = server.getAddress().getPort();
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de démarrer le serveur local pour la carte.", e);
        }
    }

    private static void servirHtml(HttpExchange exchange) throws IOException {
        byte[] contenu;
        try (InputStream in = CarteService.class.getResourceAsStream("/View/Carte_ALERTINI_OSM.html")) {
            contenu = (in != null) ? in.readAllBytes() : new byte[0];
        }
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, contenu.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(contenu);
        }
    }

    private static void servirTuile(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath(); // /tiles/{z}/{x}/{y}.png
        String cle = path.substring("/tiles/".length());
        byte[] png = CACHE_TUILES.get(cle);

        if (png == null) {
            png = telechargerTuile(cle);
            if (png != null && png.length > 0) {
                CACHE_TUILES.put(cle, png);
            }
        }

        if (png != null && png.length > 0) {
            exchange.getResponseHeaders().set("Content-Type", "image/png");
            exchange.getResponseHeaders().set("Cache-Control", "public, max-age=86400");
            exchange.sendResponseHeaders(200, png.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(png);
            }
        } else {
            exchange.sendResponseHeaders(502, -1);
            exchange.close();
        }
    }

    private static byte[] telechargerTuile(String cle) {
        String[] serveurs = {
            "https://tile.openstreetmap.org/" + cle,
            "https://a.basemaps.cartocdn.com/rastertiles/voyager/" + cle
        };
        for (String url : serveurs) {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                        .timeout(Duration.ofSeconds(8))
                        .header("User-Agent", "AlertiniTunisieApp/1.0 (JavaFX Desktop)")
                        .header("Accept", "image/png,image/*;q=0.8")
                        .GET()
                        .build();
                HttpResponse<byte[]> resp = HTTP_CLIENT.send(req, HttpResponse.BodyHandlers.ofByteArray());
                if (resp.statusCode() == 200 && resp.body() != null && resp.body().length > 100) {
                    return resp.body();
                }
            } catch (Exception e) {
                System.err.println("[CarteService] Erreur chargement tuile (" + url + ") : " + e.getMessage());
            }
        }
        return null;
    }

    public static void chargerCarte(WebView webView) {
        if (webView == null) return;
        demarrerServeurSiNecessaire();
        WebEngine engine = webView.getEngine();
        engine.setJavaScriptEnabled(true);
        engine.getLoadWorker().exceptionProperty().addListener((obs, ancien, erreur) -> {
            if (erreur != null) {
                System.err.println("[CarteService] Erreur WebEngine : " + erreur.getMessage());
            }
        });
        engine.load("http://127.0.0.1:" + port + "/Carte_ALERTINI_OSM.html#carte");
    }
}
