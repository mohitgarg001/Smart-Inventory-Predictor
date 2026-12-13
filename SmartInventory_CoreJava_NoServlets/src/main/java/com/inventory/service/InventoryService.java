package com.inventory.service;

import com.inventory.exception.InventoryException;
import com.inventory.model.Product;
import com.inventory.model.Sale;
import com.inventory.storage.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class InventoryService {
    private final FileStorage storage;
    private InventoryData data;

    public InventoryService(FileStorage storage) {
        this.storage=storage; this.data=storage.load();
        if(data.products.isEmpty() && data.sales.isEmpty()) seedDemoData();
        normalizeIds();
        storage.save(data);
    }
    private void normalizeIds(){
        if(data.products==null)data.products=new LinkedHashMap<>();
        if(data.sales==null)data.sales=new ArrayList<>();
        if(data.nextProductId<=0)data.nextProductId=data.products.keySet().stream().mapToInt(Integer::intValue).max().orElse(0)+1;
        if(data.nextSaleId<=0)data.nextSaleId=data.sales.stream().mapToInt(Sale::getId).max().orElse(0)+1;
    }
    private void seedDemoData(){
        addSeed("Wireless Mouse","Accessories","ACC-001",42,10,599);
        addSeed("Mechanical Keyboard","Accessories","ACC-002",8,10,2499);
        addSeed("USB-C Hub","Electronics","ELE-003",25,8,1299);
        addSeed("Notebook A5","Stationery","STA-004",6,15,99);
        addSeed("Water Bottle","Lifestyle","LIF-005",31,10,349);
        addSeed("Desk Lamp","Electronics","ELE-006",14,5,899);
        addSeed("Bluetooth Speaker","Electronics","ELE-007",19,6,1799);
        addSeed("Laptop Stand","Accessories","ACC-008",4,8,1199);
        addSeed("Ball Pen Pack","Stationery","STA-009",55,20,120);
        addSeed("Backpack","Lifestyle","LIF-010",12,5,1499);
        addSeed("HDMI Cable","Electronics","ELE-011",3,10,299);
        addSeed("Coffee Mug","Lifestyle","LIF-012",27,8,249);
        recordSale(1,3); recordSale(3,2); recordSale(5,4);
    }
    private void addSeed(String n,String c,String sku,int q,int r,double p){
        int id=data.nextProductId++;data.products.put(id,new Product(id,n,c,sku,q,r,p));
    }
    public synchronized List<Product> products(String query){
        String q=query==null?"":query.toLowerCase(Locale.ROOT);
        return data.products.values().stream().filter(p->p.getName().toLowerCase().contains(q)||p.getCategory().toLowerCase().contains(q)||p.getSku().toLowerCase().contains(q))
            .sorted(Comparator.comparing(Product::getName)).collect(Collectors.toList());
    }
    public synchronized Product product(int id){Product p=data.products.get(id);if(p==null)throw new InventoryException("Product not found.");return p;}
    public synchronized Product addProduct(Product p){
        validate(p,0);p.setId(data.nextProductId++);data.products.put(p.getId(),p);save();return p;
    }
    public synchronized Product updateProduct(Product p){
        if(!data.products.containsKey(p.getId()))throw new InventoryException("Product not found.");
        validate(p,p.getId());data.products.put(p.getId(),p);save();return p;
    }
    public synchronized void deleteProduct(int id){if(data.products.remove(id)==null)throw new InventoryException("Product not found.");save();}
    public synchronized void stockIn(int id,int quantity){
        if(quantity<=0)throw new InventoryException("Stock received must be greater than zero.");
        Product p=product(id);p.setQuantity(p.getQuantity()+quantity);save();
    }
    public synchronized Sale stockOut(int id,int quantity){return recordSale(id,quantity);}
    private Sale recordSale(int id,int quantity){
        if(quantity<=0)throw new InventoryException("Quantity must be greater than zero.");
        Product p=product(id);if(p.getQuantity()<quantity)throw new InventoryException("Insufficient stock. Available: "+p.getQuantity());
        p.setQuantity(p.getQuantity()-quantity);
        Sale sale=new Sale(data.nextSaleId++,id,p.getName(),quantity,LocalDateTime.now().toString().replace('T',' '));
        data.sales.add(0,sale);save();return sale;
    }
    public synchronized List<Sale> sales(){return new ArrayList<>(data.sales);}
    public synchronized Map<String,Object> dashboard(){
        Map<String,Object> m=new LinkedHashMap<>();
        int units=data.products.values().stream().mapToInt(Product::getQuantity).sum();
        int low=(int)data.products.values().stream().filter(Product::isLowStock).count();
        double value=data.products.values().stream().mapToDouble(p->p.getQuantity()*p.getPrice()).sum();
        int sold=data.sales.stream().mapToInt(Sale::getQuantity).sum();
        m.put("products",data.products.size());m.put("units",units);m.put("lowStock",low);m.put("stockValue",value);m.put("soldThisWeek",sold);
        return m;
    }
    public synchronized List<Product> lowStock(){return data.products.values().stream().filter(Product::isLowStock).collect(Collectors.toList());}
    public synchronized List<String> categories(){return data.products.values().stream().map(Product::getCategory).distinct().sorted().collect(Collectors.toList());}
    private void validate(Product p,int currentId){
        if(p.getName()==null||p.getName().isBlank()||p.getCategory()==null||p.getCategory().isBlank()||p.getSku()==null||p.getSku().isBlank())throw new InventoryException("Name, category and SKU are required.");
        if(p.getQuantity()<0||p.getReorderLevel()<0||p.getPrice()<0)throw new InventoryException("Quantity, reorder level and price cannot be negative.");
        if(data.products.values().stream().anyMatch(x->x.getId()!=currentId&&x.getSku().equalsIgnoreCase(p.getSku().trim())))throw new InventoryException("SKU already exists.");
    }
    private void save(){storage.save(data);}
}
