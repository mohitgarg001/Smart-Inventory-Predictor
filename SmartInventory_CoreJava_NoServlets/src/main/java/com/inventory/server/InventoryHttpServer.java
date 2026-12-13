package com.inventory.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.inventory.model.Product;
import com.inventory.service.InventoryService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.Executors;

public class InventoryHttpServer {
    private final InventoryService service;
    private final Gson gson = new GsonBuilder().create();
    private final Path webRoot = Paths.get("src/main/webapp").toAbsolutePath();

    public InventoryHttpServer(InventoryService service) { this.service=service; }

    public void start(int port) throws IOException {
        HttpServer server=HttpServer.create(new InetSocketAddress(port),0);
        server.createContext("/",this::handle);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("\\nSmart Inventory is running at http://localhost:"+port);
        System.out.println("Data is saved in data/inventory-data.json");
        System.out.println("Press Ctrl+C to stop the server.\\n");
    }
    private void handle(HttpExchange ex) throws IOException {
        try {
            String path=ex.getRequestURI().getPath();
            if(path.startsWith("/api/")) { handleApi(ex,path); return; }
            serveStatic(ex,path);
        } catch(Exception e) {
            sendJson(ex,400,Map.of("error",e.getMessage()==null?"Request failed":e.getMessage()));
        }
    }
    private void handleApi(HttpExchange ex,String path) throws IOException {
        String method=ex.getRequestMethod();
        if(path.equals("/api/products")) {
            if(method.equals("GET")) { sendJson(ex,200,service.products(query(ex,"q"))); return; }
            if(method.equals("POST")) { Product p=fromBody(ex); sendJson(ex,201,service.addProduct(p)); return; }
            if(method.equals("PUT")) { Product p=fromBody(ex); sendJson(ex,200,service.updateProduct(p)); return; }
            if(method.equals("DELETE")) { service.deleteProduct(Integer.parseInt(query(ex,"id"))); sendJson(ex,200,Map.of("success",true)); return; }
        }
        if(path.equals("/api/dashboard")&&method.equals("GET")) { sendJson(ex,200,service.dashboard()); return; }
        if(path.equals("/api/low-stock")&&method.equals("GET")) { sendJson(ex,200,service.lowStock()); return; }
        if(path.equals("/api/categories")&&method.equals("GET")) { sendJson(ex,200,service.categories()); return; }
        if(path.equals("/api/sales")) {
            if(method.equals("GET")) { sendJson(ex,200,service.sales()); return; }
            if(method.equals("POST")) {
                JsonObject b=body(ex); service.stockOut(b.get("productId").getAsInt(),b.get("quantity").getAsInt());
                sendJson(ex,200,Map.of("success",true)); return;
            }
        }
        if(path.equals("/api/products/stock")&&method.equals("POST")) {
            JsonObject b=body(ex);service.stockIn(b.get("productId").getAsInt(),b.get("quantity").getAsInt());
            sendJson(ex,200,Map.of("success",true));return;
        }
        sendJson(ex,404,Map.of("error","API endpoint not found."));
    }
    private Product fromBody(HttpExchange ex)throws IOException{return gson.fromJson(body(ex),Product.class);}
    private JsonObject body(HttpExchange ex)throws IOException{
        String s=new String(ex.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
        return JsonParser.parseString(s).getAsJsonObject();
    }
    private String query(HttpExchange ex,String key)throws UnsupportedEncodingException{
        String q=ex.getRequestURI().getRawQuery();if(q==null)return "";
        for(String part:q.split("&")){String[] kv=part.split("=",2);if(URLDecoder.decode(kv[0],"UTF-8").equals(key))return kv.length>1?URLDecoder.decode(kv[1],"UTF-8"):"";}
        return "";
    }
    private void serveStatic(HttpExchange ex,String requestPath)throws IOException{
        String path=requestPath.equals("/")?"/index.html":requestPath;
        Path file=webRoot.resolve("."+path).normalize();
        if(!file.startsWith(webRoot)||!Files.exists(file)||Files.isDirectory(file)){sendText(ex,404,"Not found");return;}
        String type=Files.probeContentType(file);
        if(type==null) type=path.endsWith(".js")?"application/javascript; charset=utf-8":path.endsWith(".css")?"text/css; charset=utf-8":"text/html; charset=utf-8";
        byte[] bytes=Files.readAllBytes(file);ex.getResponseHeaders().set("Content-Type",type);ex.sendResponseHeaders(200,bytes.length);
        try(OutputStream out=ex.getResponseBody()){out.write(bytes);}
    }
    private void sendJson(HttpExchange ex,int status,Object value)throws IOException{
        byte[] bytes=gson.toJson(value).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");ex.sendResponseHeaders(status,bytes.length);
        try(OutputStream out=ex.getResponseBody()){out.write(bytes);}
    }
    private void sendText(HttpExchange ex,int status,String value)throws IOException{
        byte[] bytes=value.getBytes(StandardCharsets.UTF_8);ex.getResponseHeaders().set("Content-Type","text/plain; charset=utf-8");ex.sendResponseHeaders(status,bytes.length);
        try(OutputStream out=ex.getResponseBody()){out.write(bytes);}
    }
}
