package com.inventory.storage;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.*;

public class FileStorage {
    private final Path file = Paths.get("data", "inventory-data.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public synchronized InventoryData load() {
        try {
            if (!Files.exists(file)) return new InventoryData();
            String json=Files.readString(file);
            InventoryData data=gson.fromJson(json, InventoryData.class);
            return data==null?new InventoryData():data;
        } catch(Exception e) { throw new IllegalStateException("Could not read inventory data: "+e.getMessage(),e); }
    }
    public synchronized void save(InventoryData data) {
        try {
            Files.createDirectories(file.getParent());
            Path temp=file.resolveSibling(file.getFileName()+".tmp");
            Files.writeString(temp,gson.toJson(data));
            try { Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
            catch(AtomicMoveNotSupportedException ex){Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);}
        } catch(IOException e) { throw new IllegalStateException("Could not save inventory data: "+e.getMessage(),e); }
    }
}
