package com.furnishka.orderrouting.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "trucks")
public class Truck {

    @Id
    private String truckId;

    private String type;
    private double capacityKg;
    private double capacityM3;
    private double gvwKg;
    private boolean refrigerated;
    private boolean hazmatApproved;
    private String depot;
    private String status;
	public String getTruckId() {
		return truckId;
	}
	public void setTruckId(String truckId) {
		this.truckId = truckId;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public double getCapacityKg() {
		return capacityKg;
	}
	public void setCapacityKg(double capacityKg) {
		this.capacityKg = capacityKg;
	}
	public double getCapacityM3() {
		return capacityM3;
	}
	public void setCapacityM3(double capacityM3) {
		this.capacityM3 = capacityM3;
	}
	public double getGvwKg() {
		return gvwKg;
	}
	public void setGvwKg(double gvwKg) {
		this.gvwKg = gvwKg;
	}
	public boolean isRefrigerated() {
		return refrigerated;
	}
	public void setRefrigerated(boolean refrigerated) {
		this.refrigerated = refrigerated;
	}
	public boolean isHazmatApproved() {
		return hazmatApproved;
	}
	public void setHazmatApproved(boolean hazmatApproved) {
		this.hazmatApproved = hazmatApproved;
	}
	public String getDepot() {
		return depot;
	}
	public void setDepot(String depot) {
		this.depot = depot;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
    
}

