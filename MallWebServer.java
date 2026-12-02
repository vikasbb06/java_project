
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MallWebServer {

    static Mall mall = new Mall();

    // HTML Page Template
    static String page(String title, String content) {

        return """
        <!DOCTYPE html>
        <html>
        <head>
        <title>""" + escape(title) + """
        </title>

        <meta name="viewport" content="width=device-width, initial-scale=1">

        <style>

        body {
            font-family: Arial, sans-serif;
            background: #f1f5f9;
            margin: 0;
            color: #1e293b;
        }

        header {
            background: #172554;
            color: white;
            padding: 22px;
            text-align: center;
        }

        nav {
            background: #1e3a8a;
            padding: 15px;
            text-align: center;
        }

        nav a {
            color: white;
            text-decoration: none;
            margin: 12px;
            font-weight: bold;
        }

        main {
            max-width: 950px;
            margin: 30px auto;
            background: white;
            padding: 25px;
            border-radius: 12px;
        }

        .menu {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 15px;
        }

        .card {
            background: #eff6ff;
            padding: 20px;
            border-radius: 10px;
            border: 1px solid #bfdbfe;
        }

        a.button, button {
            display: inline-block;
            background: #2563eb;
            color: white;
            border: none;
            padding: 11px 17px;
            border-radius: 6px;
            text-decoration: none;
            cursor: pointer;
        }

        input, select {
            padding: 10px;
            margin: 8px 0 15px;
            width: 90%;
            max-width: 350px;
            border: 1px solid #cbd5e1;
            border-radius: 5px;
        }

        table {
            width: 100%;
            border-collapse: collapse;
        }

        th, td {
            padding: 12px;
            border-bottom: 1px solid #ddd;
            text-align: left;
        }

        th {
            background: #dbeafe;
        }

        .success {
            color: green;
            font-weight: bold;
        }

        .error {
            color: red;
            font-weight: bold;
        }

        footer {
            text-align: center;
            padding: 20px;
            color: #64748b;
        }

        </style>
        </head>

        <body>

        <header>
        <h1>MALL BILLING SYSTEM</h1>
        <p>Product and Inventory Management</p>
        </header>

        <nav>
        <a href="/">Home</a>
        <a href="/products">Products</a>
        <a href="/add-product">Add Product</a>
        <a href="/import">Import Stock</a>
        <a href="/update">Update Stock</a>
        <a href="/bill">Generate Bill</a>
        <a href="/exit">Exit</a>
        </nav>

        <main>
        """ + content + """
        </main>

        <footer>
        Java OOP Based Mall Billing System
        </footer>

        </body>
        </html>
        """;
    }

    // Escape HTML Special Characters
    static String escape(String value) {

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    // Send HTML Response
    static void send(HttpExchange exchange, String content)
            throws IOException {

        byte[] data = content.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "text/html; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, data.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }

    // Read Form Data
    static Map<String, String> readForm(HttpExchange exchange)
            throws IOException {

        String data = new String(
            exchange.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        Map<String, String> form = new HashMap<>();

        for (String pair : data.split("&")) {

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                parts[0], StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                : "";

            form.put(key, value);
        }

        return form;
    }

    // Product Table
    static String productTable() {

        StringBuilder html = new StringBuilder();

        html.append("""
        <h2>Available Products</h2>
        <table>
        <tr>
        <th>ID</th>
        <th>Name</th>
        <th>Category</th>
        <th>Price</th>
        <th>Stock</th>
        </tr>
        """);

        for (Product p : mall.getProducts()) {

            html.append("<tr>");

            html.append("<td>").append(p.getId()).append("</td>");
            html.append("<td>").append(escape(p.getName())).append("</td>");
            html.append("<td>").append(escape(p.getCategory())).append("</td>");
            html.append("<td>Rs. ").append(p.getPrice()).append("</td>");
            html.append("<td>").append(p.getStock()).append("</td>");

            html.append("</tr>");
        }

        html.append("</table>");

        return html.toString();
    }

    // Home Page
    static String homePage() {

        return """
        <h2>Welcome to Mall Billing System</h2>
        <p>Select a module to continue.</p>

        <div class="menu">

        <div class="card">
        <h3>1. View Products</h3>
        <p>View products, prices and stock.</p>
        <a class="button" href="/products">Open</a>
        </div>

        <div class="card">
        <h3>2. Add Product</h3>
        <p>Add a new grocery or electronics product.</p>
        <a class="button" href="/add-product">Open</a>
        </div>

        <div class="card">
        <h3>3. Import Stock</h3>
        <p>Add additional product stock.</p>
        <a class="button" href="/import">Open</a>
        </div>

        <div class="card">
        <h3>4. Update Stock</h3>
        <p>Modify available stock quantity.</p>
        <a class="button" href="/update">Open</a>
        </div>

        <div class="card">
        <h3>5. Generate Bill</h3>
        <p>Select products and generate a bill.</p>
        <a class="button" href="/bill">Open</a>
        </div>

        <div class="card">
        <h3>6. Exit</h3>
        <p>Exit the application.</p>
        <a class="button" href="/exit">Open</a>
        </div>

        </div>
        """;
    }

    // Handle Browser Requests
    static void handle(HttpExchange exchange) throws IOException {

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {

            // HOME MODULE
            if (path.equals("/") && method.equals("GET")) {

                send(exchange, page("Home", homePage()));
            }

            // VIEW PRODUCTS MODULE
            else if (path.equals("/products") && method.equals("GET")) {

                send(exchange, page("Products", productTable()));
            }

            // ADD PRODUCT FORM
            else if (path.equals("/add-product") && method.equals("GET")) {

                String html = """
                <h2>Add New Product</h2>
                <p>Enter the details of the product you want to add.</p>

                <form method="POST" action="/add-product">

                <label>Product ID</label><br>
                <input type="number" name="id" min="1" required><br>

                <label>Product Name</label><br>
                <input type="text" name="name" maxlength="100" required><br>

                <label>Product Category</label><br>
                <select name="category" required>
                    <option value="">Select Category</option>
                    <option value="Grocery">Grocery</option>
                    <option value="Electronics">Electronics</option>
                </select><br><br>

                <label>Product Price (Rs.)</label><br>
                <input type="number" name="price" min="0.01" step="0.01" required><br>

                <label>Initial Stock Quantity</label><br>
                <input type="number" name="stock" min="0" required><br>

                <button type="submit">Add Product</button>
                </form>
                """;

                send(exchange, page("Add Product", html));
            }

            // ADD PRODUCT ACTION
            else if (path.equals("/add-product") && method.equals("POST")) {

                Map<String, String> form = readForm(exchange);

                int id = Integer.parseInt(form.get("id"));
                String name = form.get("name");
                String category = form.get("category");
                double price = Double.parseDouble(form.get("price"));
                int stock = Integer.parseInt(form.get("stock"));

                mall.addProduct(id, name, price, stock, category);

                String html = """
                <h2 class='success'>Product Added Successfully!</h2>
                <p>The new product is now available in the Products list and Generate Bill module.</p>
                <a class='button' href='/add-product'>Add Another Product</a>
                <a class='button' href='/products'>View Products</a>
                """ + productTable();

                send(exchange, page("Product Added", html));
            }

            // IMPORT STOCK FORM
            else if (path.equals("/import") && method.equals("GET")) {

                String html = """
                <h2>Import Stock</h2>

                <form method="POST" action="/import">

                <label>Product ID</label><br>
                <input type="number" name="id" min="1" required><br>

                <label>Import Quantity</label><br>
                <input type="number" name="qty" min="1" required><br>

                <button type="submit">Import Stock</button>
                </form>
                """ + productTable();

                send(exchange, page("Import Stock", html));
            }

            // IMPORT STOCK ACTION
            else if (path.equals("/import") && method.equals("POST")) {

                Map<String, String> form = readForm(exchange);

                int id = Integer.parseInt(form.get("id"));
                int qty = Integer.parseInt(form.get("qty"));

                mall.importStock(id, qty);

                send(exchange, page("Success",
                    "<h2 class='success'>Stock Imported Successfully!</h2>"
                    + productTable()));
            }

            // UPDATE STOCK FORM
            else if (path.equals("/update") && method.equals("GET")) {

                String html = """
                <h2>Update Stock</h2>

                <form method="POST" action="/update">

                <label>Product ID</label><br>
                <input type="number" name="id" min="1" required><br>

                <label>New Stock Quantity</label><br>
                <input type="number" name="qty" min="0" required><br>

                <button type="submit">Update Stock</button>
                </form>
                """ + productTable();

                send(exchange, page("Update Stock", html));
            }

            // UPDATE STOCK ACTION
            else if (path.equals("/update") && method.equals("POST")) {

                Map<String, String> form = readForm(exchange);

                int id = Integer.parseInt(form.get("id"));
                int qty = Integer.parseInt(form.get("qty"));

                mall.updateStock(id, qty);

                send(exchange, page("Success",
                    "<h2 class='success'>Stock Updated Successfully!</h2>"
                    + productTable()));
            }

            // GENERATE BILL FORM
            else if (path.equals("/bill") && method.equals("GET")) {

                StringBuilder html = new StringBuilder();

                html.append("""
                <h2>Generate Customer Bill</h2>

                <form method="POST" action="/bill">

                <table>
                <tr>
                <th>Product</th>
                <th>Price</th>
                <th>Available Stock</th>
                <th>Quantity</th>
                </tr>
                """);

                for (Product p : mall.getProducts()) {

                    html.append("<tr>");

                    html.append("<td>")
                        .append(escape(p.getName()))
                        .append("</td>");

                    html.append("<td>Rs. ")
                        .append(p.getPrice())
                        .append("</td>");

                    html.append("<td>")
                        .append(p.getStock())
                        .append("</td>");

                    html.append("<td><input type='number' min='0' max='")
                        .append(p.getStock())
                        .append("' name='qty-")
                        .append(p.getId())
                        .append("' value='0'></td>");

                    html.append("</tr>");
                }

                html.append("""
                </table>
                <br>
                <button type="submit">Generate Bill</button>
                </form>
                """);

                send(exchange, page("Generate Bill", html.toString()));
            }

            // GENERATE BILL ACTION
            else if (path.equals("/bill") && method.equals("POST")) {

                Map<String, String> form = readForm(exchange);

                Map<Integer, Integer> quantities = new HashMap<>();

                for (Product p : mall.getProducts()) {

                    int qty = Integer.parseInt(
                        form.getOrDefault("qty-" + p.getId(), "0")
                    );

                    quantities.put(p.getId(), qty);
                }

                Bill bill = mall.generateBill(quantities);

                if (bill.getItems().isEmpty()) {

                    send(exchange, page("Bill Cancelled",
                        "<h2 class='error'>Bill Cancelled. Cart is Empty!</h2>"));

                    return;
                }

                StringBuilder html = new StringBuilder();

                html.append("""
                <h2>Customer Bill</h2>

                <table>
                <tr>
                <th>Product</th>
                <th>Quantity</th>
                <th>Price</th>
                <th>Amount</th>
                </tr>
                """);

                for (CartItem item : bill.getItems()) {

                    html.append("<tr>");

                    html.append("<td>")
                        .append(escape(item.getProduct().getName()))
                        .append("</td>");

                    html.append("<td>")
                        .append(item.getQuantity())
                        .append("</td>");

                    html.append("<td>Rs. ")
                        .append(item.getProduct().getPrice())
                        .append("</td>");

                    html.append("<td>Rs. ")
                        .append(item.getAmount())
                        .append("</td>");

                    html.append("</tr>");
                }

                html.append("</table>");

                html.append("<h3>Total Amount: Rs. ")
                    .append(bill.getTotal())
                    .append("</h3>");

                html.append("<h3>Discount: Rs. ")
                    .append(bill.getDiscount())
                    .append("</h3>");

                html.append("<h2>Final Amount: Rs. ")
                    .append(bill.getFinalAmount())
                    .append("</h2>");

                html.append("<a class='button' href='/bill'>New Bill</a>");

                send(exchange, page("Customer Bill", html.toString()));
            }

            // EXIT MODULE
            else if (path.equals("/exit") && method.equals("GET")) {

                send(exchange, page("Exit",
                    "<h2>Thank You for Visiting!</h2>"
                    + "<p>You may close this browser tab.</p>"
                    + "<p>To stop the server, press Ctrl+C in Terminal.</p>"));
            }

            else {

                send(exchange, page("Not Found",
                    "<h2>Page Not Found!</h2>"));
            }

        } catch (Exception e) {

            String message = e.getMessage() == null
                ? "Invalid input" : e.getMessage();

            String error = "<h2 class='error'>Error: "
                + escape(message)
                + "</h2><a class='button' href='/'>Go Home</a>";

            send(exchange, page("Error", error));
        }
    }

    // Start Web Server
    // Start Web Server
public static void main(String[] args) throws IOException 
{

    int port = Integer.parseInt(
        System.getenv().getOrDefault("PORT", "8080")
    );

    HttpServer server = HttpServer.create(
        new InetSocketAddress("0.0.0.0", port), 0
    );

    server.createContext("/", MallWebServer::handle);

    server.start();

    System.out.println("Mall Billing Web Application Started!");
    System.out.println("Server running on port: " + port);
}
}