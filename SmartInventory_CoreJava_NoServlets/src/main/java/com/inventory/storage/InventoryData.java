package com.inventory.storage;
import com.inventory.model.Product;
import com.inventory.model.Sale;
import java.util.*;
public class InventoryData {
    public Map<Integer,Product> products = new LinkedHashMap<>();
    public List<Sale> sales = new ArrayList<>();
    public int nextProductId=1, nextSaleId=1;
}
