package com.furnishka.orderrouting.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "drivers")
public class Driver {

    @Id
    private String driverId;

    private String name;
    private String licenceClass;
    private boolean hazmatCertified;
    private String depot;
    private double hoursDrivenToday;
    private boolean onDuty;
    private double rating;
	public String getDriverId() {
		return driverId;
	}
	public void setDriverId(String driverId) {
		this.driverId = driverId;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getLicenceClass() {
		return licenceClass;
	}
	public void setLicenceClass(String licenceClass) {
		this.licenceClass = licenceClass;
	}
	public boolean isHazmatCertified() {
		return hazmatCertified;
	}
	public void setHazmatCertified(boolean hazmatCertified) {
		this.hazmatCertified = hazmatCertified;
	}
	public String getDepot() {
		return depot;
	}
	public void setDepot(String depot) {
		this.depot = depot;
	}
	public double getHoursDrivenToday() {
		return hoursDrivenToday;
	}
	public void setHoursDrivenToday(double hoursDrivenToday) {
		this.hoursDrivenToday = hoursDrivenToday;
	}
	public boolean isOnDuty() {
		return onDuty;
	}
	public void setOnDuty(boolean onDuty) {
		this.onDuty = onDuty;
	}
	public double getRating() {
		return rating;
	}
	public void setRating(double rating) {
		this.rating = rating;
	}
    
}