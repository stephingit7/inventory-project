package model;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // unique = true prevents duplicate product names
    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private int currentStock;

    @Column(nullable = false)
    private int leadTime;

    // ─── Constructors ─────────────────────────────────────────────

    public Product() {}

    public Product(String name, int currentStock, int leadTime) {
        this.name = name;
        this.currentStock = currentStock;
        this.leadTime = leadTime;
    }

    // ─── Getters & Setters ────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCurrentStock() { return currentStock; }
    public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }

    public int getLeadTime() { return leadTime; }
    public void setLeadTime(int leadTime) { this.leadTime = leadTime; }
}