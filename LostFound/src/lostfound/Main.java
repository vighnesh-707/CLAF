package lostfound;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lostfound.exception.InvalidItemException;
import lostfound.exception.ItemNotFoundException;
import lostfound.model.Category;
import lostfound.model.Item;
import lostfound.model.LostItem;
import lostfound.service.ItemService;
import lostfound.thread.MatchFinder;

public class Main {
    private static final int PORT =
            Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
    private static final ItemService service = new ItemService();

    public static void main(String[] args) throws IOException {
        var server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
        server.createContext("/", Main::handle);
        server.start();
        System.out.println("Open http://localhost:" + PORT);
    }

    private static void handle(HttpExchange ex) throws IOException {
        String message = "";
        String keyword = "";
        try {
            String path = ex.getRequestURI().getPath();
            if (ex.getRequestMethod().equals("POST")) {
                var body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                var form = parse(body);
                if (path.equals("/add")) {
                    Item item = service.add(form.get("type"), form.get("name"),
                            form.get("category"), form.get("place"), form.get("contact"));
                    message = "Saved " + item.getType() + " item #" + item.getId();
                } else if (path.equals("/return")) {
                    int id = Integer.parseInt(form.get("id"));   // wrapper class
                    service.markReturned(id);
                    message = "Item #" + id + " marked as returned";
                }
            } else {
                var query = parse(ex.getRequestURI().getRawQuery());
                keyword = query.getOrDefault("q", "");
            }
        } catch (InvalidItemException | ItemNotFoundException e) {
            message = "Error: " + e.getMessage();
        } catch (NumberFormatException e) {
            message = "Error: id must be a number";
        } finally {
            System.out.println(ex.getRequestMethod() + " " + ex.getRequestURI());
        }
        send(ex, page(message, keyword));
    }

    private static Map<String, String> parse(String data) {
        var map = new HashMap<String, String>();
        if (data == null || data.isEmpty()) return map;
        for (String pair : data.split("&")) {
            String[] parts = pair.split("=", 2);
            String value = parts.length > 1 ? parts[1] : "";
            map.put(parts[0], URLDecoder.decode(value, StandardCharsets.UTF_8));
        }
        return map;
    }

    // Stops typed text from being treated as HTML
    private static String safe(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String page(String message, String keyword) {
        var html = new StringBuilder("""
            <!DOCTYPE html><html><head><meta charset="utf-8">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <title>Campus Lost and Found</title><style>
            body{font-family:sans-serif;max-width:850px;margin:auto;padding:16px;background:#f4f6f8}
            h1{color:#1f4e79} form.box{background:#fff;padding:12px;border-radius:8px;margin-bottom:12px}
            input,select,button{padding:7px;margin:3px} button{background:#1f4e79;color:#fff;border:0}
            table{width:100%;border-collapse:collapse;background:#fff}
            td,th{border:1px solid #ddd;padding:7px;text-align:left}
            </style></head><body><h1>Campus Lost and Found</h1>
            """);
        if (!message.isEmpty()) html.append("<p><b>").append(safe(message)).append("</b></p>");

        html.append("<form class='box' method='post' action='/add'><select name='type'>")
            .append("<option>LOST</option><option>FOUND</option></select>")
            .append("<input name='name' placeholder='Item name' required><select name='category'>");
        for (Category c : Category.values()) {
            html.append("<option>").append(c).append("</option>");
        }
        html.append("</select><input name='place' placeholder='Place' required>")
            .append("<input name='contact' placeholder='Your contact' required>")
            .append("<button>Report item</button></form>");

        html.append("<form class='box' method='get' action='/'><input name='q' value=\"")
            .append(safe(keyword)).append("\" placeholder='Search name or place'>")
            .append("<button>Search</button></form>");

        html.append("<table><tr><th>ID</th><th>Type</th><th>Item</th><th>Category</th>")
            .append("<th>Place</th><th>Contact</th><th>Status</th></tr>");
        for (Item i : service.search(keyword)) {
            html.append("<tr><td>").append(i.getId())
                .append("</td><td>").append(i.getType())
                .append("</td><td>").append(safe(i.getName()))
                .append("</td><td>").append(i.getCategory())
                .append("</td><td>").append(safe(i.getPlace()))
                .append("</td><td>").append(safe(i.getContact()))
                .append("</td><td>");
            if (i.isReturned()) {
                html.append("Returned");
            } else {
                html.append("<form method='post' action='/return'><input type='hidden' name='id' value='")
                    .append(i.getId()).append("'><button>Mark returned</button></form>");
            }
            html.append("</td></tr>");
        }
        html.append("</table><h2>Possible matches</h2><ul>");
        for (MatchFinder f : findMatches()) {
            for (Item m : f.getMatches()) {
                html.append("<li>Lost #").append(f.getLost().getId()).append(" (")
                    .append(safe(f.getLost().getName())).append(") may be found item #")
                    .append(m.getId()).append(" at ").append(safe(m.getPlace())).append("</li>");
            }
        }
        return html.append("</ul></body></html>").toString();
    }

    private static List<MatchFinder> findMatches() {
        var finders = new ArrayList<MatchFinder>();
        for (Item item : service.all()) {
            if (item instanceof LostItem && !item.isReturned()) {
                var finder = new MatchFinder(item, service);
                finders.add(finder);
                finder.start();                 // threads run side by side
            }
        }
        for (MatchFinder finder : finders) {
            try {
                finder.join();                  // wait for each one to finish
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return finders;
    }

    private static void send(HttpExchange ex, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}
