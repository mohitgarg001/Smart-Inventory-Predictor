package com.inventory;
import com.inventory.service.InventoryService;
import com.inventory.storage.FileStorage;
import com.inventory.server.InventoryHttpServer;

public class Main {
    public static void main(String[] args) throws Exception {
        int port=8080;
        if(args.length>0) port=Integer.parseInt(args[0]);
        InventoryService service=new InventoryService(new FileStorage());
        new InventoryHttpServer(service).start(port);
    }
}
