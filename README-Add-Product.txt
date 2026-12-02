MALL BILLING SYSTEM - UPDATED PROJECT

New module: Add Product

How to run (JDK 15 or newer):
1. Open this folder in a terminal.
2. Compile:
   javac *.java
3. Start the web server:
   java MallWebServer
4. Open this URL in your browser:
   http://localhost:8080

Add Product fields:
- Product ID
- Product Name
- Category (Grocery or Electronics)
- Price
- Initial Stock Quantity

Validation:
- Product ID must be unique.
- Price must be greater than zero.
- Stock quantity cannot be negative.
- Category must be selected.

Note:
This project currently stores products in an ArrayList in memory. Products added during a
running session appear in Products and Generate Bill, but the added products reset when
the server is restarted. Persistent database/file storage is not part of the original project.
