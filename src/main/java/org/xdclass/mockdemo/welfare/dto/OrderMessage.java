package org.xdclass.mockdemo.welfare.dto;

public class OrderMessage {
    private String orderId;
    private Long userId;
    private Long packageId;
    private String address;

    public OrderMessage() {
    }

    public OrderMessage(String orderId, Long userId, Long packageId, String address) {
        this.orderId = orderId;
        this.userId = userId;
        this.packageId = packageId;
        this.address = address;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPackageId() {
        return packageId;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
