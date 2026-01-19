import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Main {
    private static ParkingManager pm = new ParkingManager(10); // 10 slots

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/status", new StatusHandler());
        server.createContext("/add", new AddHandler());
        server.createContext("/active", new ActiveHandler());
        server.createContext("/exit", new ExitHandler());
        server.createContext("/search", new SearchHandler());
        server.createContext("/recent", new RecentHandler());
        server.createContext("/waiting", new WaitingHandler());
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("Server started on port 8080");
    }

    static class StatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{\"total\":" + pm.getTotalSlots() + ",\"occupied\":" + pm.getOccupiedSlots() + ",\"available\":" + pm.getAvailableSlots() + ",\"waiting\":" + pm.getWaitingCount() + "}";
            sendResponse(exchange, response);
        }
    }

    static class AddHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
                BufferedReader br = new BufferedReader(isr);
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                String body = sb.toString();
                // Parse simple form: vehicleNumber=ABC&vehicleType=Car&slotNumber=5
                Map<String, String> params = parseFormData(body);
                String vehicleNumber = params.get("vehicleNumber");
                String vehicleType = params.get("vehicleType");
                String slotNumberStr = params.get("slotNumber");
                long arrivalTime = System.currentTimeMillis();
                int slot;
                slot = -1;
                if (slotNumberStr != null && !slotNumberStr.isEmpty()) {
                    try {
                        int requestedSlot = Integer.parseInt(slotNumberStr);
                        slot = pm.assignSpecificSlot(requestedSlot);
                    } catch (NumberFormatException e) {
                        String response = "{\"status\":\"error\",\"message\":\"Invalid slot number\"}";
                        sendResponse(exchange, response);
                        return;
                    }
                } else {
                    slot = pm.assignSlot();
                }
                
                if (slot != -1) {
                    // Slot available - add directly to parking
                    Vehicle v = new Vehicle(vehicleNumber, vehicleType, slot, arrivalTime);
                    pm.addVehicle(v);
                    String response = "{\"status\":\"success\",\"message\":\"Vehicle added to slot " + slot + "\"}";
                    sendResponse(exchange, response);
                } else {
                    // No slot available - add to queue
                    Vehicle v = new Vehicle(vehicleNumber, vehicleType, -1, arrivalTime);
                    pm.addVehicle(v); // This will add to queue
                    String response = "{\"status\":\"queued\",\"message\":\"Parking full, added to waiting queue\"}";
                    sendResponse(exchange, response);
                }
            } else {
                sendResponse(exchange, "{\"status\":\"error\",\"message\":\"Method not allowed\"}");
            }
        }
    }

    static class ActiveHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            if (query != null && query.contains("sort=arrival")) {
                pm.sortByArrivalTime();
            } else if (query != null && query.contains("sort=slot")) {
                pm.sortBySlotNumber();
            } else if (query != null && query.contains("sort=vehicle")) {
                pm.sortByVehicleNumber();
            }
            ArrayList<Vehicle> vehicles = pm.getParkedVehicles();
            StringBuilder sb = new StringBuilder();
            sb.append("{\"vehicles\":[");
            for (int i = 0; i < vehicles.size(); i++) {
                Vehicle v = vehicles.get(i);
                sb.append("{\"vehicleNumber\":\"").append(v.getVehicleNumber()).append("\",");
                sb.append("\"vehicleType\":\"").append(v.getVehicleType()).append("\",");
                sb.append("\"slotNumber\":").append(v.getSlotNumber()).append(",");
                sb.append("\"arrivalTime\":").append(v.getArrivalTime()).append("}");
                if (i < vehicles.size() - 1) sb.append(",");
            }
            sb.append("]}");
            sendResponse(exchange, sb.toString());
        }
    }

    static class ExitHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
                BufferedReader br = new BufferedReader(isr);
                String body = br.readLine();
                Map<String, String> params = parseFormData(body);
                String vehicleNumber = params.get("vehicleNumber");
                Vehicle v = pm.removeVehicle(vehicleNumber);
                if (v != null) {
                    String response = "{\"status\":\"success\",\"exitTime\":" + v.getExitTime() + ",\"duration\":" + v.getParkingDuration() + "}";
                    sendResponse(exchange, response);
                } else {
                    String response = "{\"status\":\"error\",\"message\":\"Vehicle not found\"}";
                    sendResponse(exchange, response);
                }
            } else {
                sendResponse(exchange, "{\"status\":\"error\",\"message\":\"Method not allowed\"}");
            }
        }
    }

    static class SearchHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = parseQuery(query);
            String vehicleNumber = params.get("vehicleNumber");
            Vehicle v = pm.searchVehicle(vehicleNumber);
            if (v != null) {
                String response = "{\"found\":true,\"vehicle\":{\"vehicleNumber\":\"" + v.getVehicleNumber() + "\",\"vehicleType\":\"" + v.getVehicleType() + "\",\"slotNumber\":" + v.getSlotNumber() + ",\"arrivalTime\":" + v.getArrivalTime() + "}}";
                sendResponse(exchange, response);
            } else {
                String response = "{\"found\":false,\"message\":\"Vehicle not found\"}";
                sendResponse(exchange, response);
            }
        }
    }

    static class RecentHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            ArrayList<Vehicle> recent = pm.getRecentExits();
            StringBuilder sb = new StringBuilder();
            sb.append("{\"vehicles\":[");
            int count = Math.min(5, recent.size());
            for (int i = 0; i < count; i++) {
                Vehicle v = recent.get(i);
                sb.append("{\"vehicleNumber\":\"").append(v.getVehicleNumber()).append("\",");
                sb.append("\"slotNumber\":").append(v.getSlotNumber()).append(",");
                sb.append("\"exitTime\":").append(v.getExitTime()).append(",");
                sb.append("\"duration\":").append(v.getParkingDuration()).append("}");
                if (i < count - 1) sb.append(",");
            }
            sb.append("]}");
            sendResponse(exchange, sb.toString());
        }
    }

    static class WaitingHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Queue<Vehicle> waiting = pm.getWaitingQueue();
            StringBuilder sb = new StringBuilder();
            sb.append("{\"vehicles\":[");
            List<Vehicle> waitingList = new ArrayList<>(waiting);
            for (int i = 0; i < waitingList.size(); i++) {
                Vehicle v = waitingList.get(i);
                sb.append("{\"vehicleNumber\":\"").append(v.getVehicleNumber()).append("\",");
                sb.append("\"vehicleType\":\"").append(v.getVehicleType()).append("\",");
                sb.append("\"arrivalTime\":").append(v.getArrivalTime()).append("}");
                if (i < waitingList.size() - 1) sb.append(",");
            }
            sb.append("]}");
            sendResponse(exchange, sb.toString());
        }
    }

    private static void sendResponse(HttpExchange exchange, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private static Map<String, String> parseFormData(String data) {
        Map<String, String> map = new HashMap<>();
        if (data == null) return map;
        String[] pairs = data.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                try {
                    map.put(URLDecoder.decode(keyValue[0], "UTF-8"), URLDecoder.decode(keyValue[1], "UTF-8"));
                } catch (UnsupportedEncodingException e) {
                    // UTF-8 is always supported
                }
            }
        }
        return map;
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null) return map;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                try {
                    map.put(URLDecoder.decode(keyValue[0], "UTF-8"), URLDecoder.decode(keyValue[1], "UTF-8"));
                } catch (UnsupportedEncodingException e) {
                    // UTF-8 is always supported
                }
            }
        }
        return map;
    }
}