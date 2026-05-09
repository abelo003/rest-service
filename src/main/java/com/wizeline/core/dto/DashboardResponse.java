package com.wizeline.core.dto;

import com.wizeline.core.entity.OrderEntity;

public class DashboardResponse {
    private CustomerResponse customer;
    private java.util.List<OrderEntity> orders;
    private int reportSize;

    @java.beans.ConstructorProperties({"customer", "orders", "reportSize"})
    DashboardResponse(CustomerResponse customer, java.util.List<OrderEntity> orders, int reportSize) {
        this.customer = customer;
        this.orders = orders;
        this.reportSize = reportSize;
    }

    public static DashboardResponseBuilder builder() {
        return new DashboardResponseBuilder();
    }

    public CustomerResponse getCustomer() {
        return this.customer;
    }

    public java.util.List<OrderEntity> getOrders() {
        return this.orders;
    }

    public int getReportSize() {
        return this.reportSize;
    }

    public static class DashboardResponseBuilder {
        private CustomerResponse customer;
        private java.util.List<OrderEntity> orders;
        private int reportSize;

        DashboardResponseBuilder() {
        }

        public DashboardResponse.DashboardResponseBuilder customer(CustomerResponse customer) {
            this.customer = customer;
            return this;
        }

        public DashboardResponse.DashboardResponseBuilder orders(java.util.List<OrderEntity> orders) {
            this.orders = orders;
            return this;
        }

        public DashboardResponse.DashboardResponseBuilder reportSize(int reportSize) {
            this.reportSize = reportSize;
            return this;
        }

        public DashboardResponse build() {
            return new DashboardResponse(this.customer, this.orders, this.reportSize);
        }

        public String toString() {
            return "DashboardResponse.DashboardResponseBuilder(customer=" + this.customer + ", orders=" + this.orders + ", reportSize=" + this.reportSize + ")";
        }
    }

}
