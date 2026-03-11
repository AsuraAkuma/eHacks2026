package ehacks._6.server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "shirt_sizes")
public class ShirtSize {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "size_id")
    private Byte sizeId;

    @Column(name = "size_name", nullable = false)
    private String sizeName;

    @Column(name = "size_amount", nullable = false)
    private Short sizeAmount;

    public ShirtSize() {
    }

    // Getters and Setters
    public Byte getSizeId() {
        return sizeId;
    }

    public void setSizeId(Byte sizeId) {
        this.sizeId = sizeId;
    }

    public String getSizeName() {
        return sizeName;
    }

    public void setSizeName(String sizeName) {
        this.sizeName = sizeName;
    }

    public Short getSizeAmount() {
        return sizeAmount;
    }

    public void setSizeAmount(Short sizeAmount) {
        this.sizeAmount = sizeAmount;
    }
}
