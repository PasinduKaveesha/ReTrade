package lk.jiat.v1.retrade.model;

public class Watchlist {
    private Long id;
    private String userId;
    private String itemId;
    private Long addedAt;

    public Watchlist() {}

    public Watchlist(String userId, String itemId) {
        this.userId = userId;
        this.itemId = itemId;
    }

    public Long getId() { return id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }
    public Long getAddedAt() { return addedAt; }
}