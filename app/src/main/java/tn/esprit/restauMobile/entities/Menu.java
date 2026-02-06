package tn.esprit.restauMobile.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(
        tableName = "menu",
        foreignKeys = @ForeignKey(
                entity = Restaurant.class,
                parentColumns = "restaurantId",
                childColumns = "restaurantId",
                onDelete = ForeignKey.CASCADE))
public class Menu {

    @PrimaryKey(autoGenerate = true)
    private int menuId;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "price")
    private double price;

    // Foreign key to Restaurant (one-to-many relationship)

    private int restaurantId;

    // Getters and setters
    public int getMenuId() {
        return menuId;
    }

    public void setMenuId(int menuId) {
        this.menuId = menuId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(int restaurantId) {
        this.restaurantId = restaurantId;
    }

    public Menu(int menuId,  String description, String name, double price,int restaurantId) {
        this.menuId = menuId;
        this.restaurantId = restaurantId;
        this.description = description;
        this.price = price;
        this.name = name;
    }

    public Menu() {
    }
}
