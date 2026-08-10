package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponse {

    private Long id;
    private Long ownerId;
    private String ownerName;
    private String vehicleNumber;
    private String vehicleType;
    private String vehicleModel;
    private String vehicleMake;
    private LocalDate registrationDate;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getVehicleModel() { return vehicleModel; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }

    public String getVehicleMake() { return vehicleMake; }
    public void setVehicleMake(String vehicleMake) { this.vehicleMake = vehicleMake; }

    @com.fasterxml.jackson.annotation.JsonProperty("brand")
    public String getBrand() { return vehicleMake; }

    @com.fasterxml.jackson.annotation.JsonProperty("make")
    public String getMake() { return vehicleMake; }

    @com.fasterxml.jackson.annotation.JsonProperty("model")
    public String getModel() { return vehicleModel; }

    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }


    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static VehicleResponseBuilder builder() {
        return new VehicleResponseBuilder();
    }

    public static class VehicleResponseBuilder {
        private Long id;
        private Long ownerId;
        private String ownerName;
        private String vehicleNumber;
        private String vehicleType;
        private String vehicleModel;
        private String vehicleMake;
        private LocalDate registrationDate;
        private LocalDateTime createdAt;

        public VehicleResponseBuilder id(Long id) { this.id = id; return this; }
        public VehicleResponseBuilder ownerId(Long ownerId) { this.ownerId = ownerId; return this; }
        public VehicleResponseBuilder ownerName(String ownerName) { this.ownerName = ownerName; return this; }
        public VehicleResponseBuilder vehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; return this; }
        public VehicleResponseBuilder vehicleType(String vehicleType) { this.vehicleType = vehicleType; return this; }
        public VehicleResponseBuilder vehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; return this; }
        public VehicleResponseBuilder vehicleMake(String vehicleMake) { this.vehicleMake = vehicleMake; return this; }
        public VehicleResponseBuilder registrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; return this; }
        public VehicleResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public VehicleResponse build() {
            VehicleResponse v = new VehicleResponse();
            v.id = this.id;
            v.ownerId = this.ownerId;
            v.ownerName = this.ownerName;
            v.vehicleNumber = this.vehicleNumber;
            v.vehicleType = this.vehicleType;
            v.vehicleModel = this.vehicleModel;
            v.vehicleMake = this.vehicleMake;
            v.registrationDate = this.registrationDate;
            v.createdAt = this.createdAt;
            return v;
        }
    }
}
