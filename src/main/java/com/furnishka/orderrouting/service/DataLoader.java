
package com.furnishka.orderrouting.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.furnishka.orderrouting.entity.Driver;
import com.furnishka.orderrouting.entity.Truck;
import com.furnishka.orderrouting.entity.Order;

import com.furnishka.orderrouting.repository.DriverRepository;
import com.furnishka.orderrouting.repository.TruckRepository;
import com.furnishka.orderrouting.repository.OrderRepository;

@Component
public class DataLoader implements CommandLineRunner {

    private final DriverRepository driverRepository;
    private final TruckRepository truckRepository;
    private final OrderRepository orderRepository;

    public DataLoader(DriverRepository driverRepository,
                      TruckRepository truckRepository,
                      OrderRepository orderRepository) {
        this.driverRepository = driverRepository;
        this.truckRepository = truckRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        loadDrivers();
        loadTrucks();
        loadOrders();

        System.out.println("CSV DATA LOADED SUCCESSFULLY!");
    }

    private void loadDrivers() throws Exception {
        if (driverRepository.count() > 0) return;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                    new ClassPathResource("data/drivers.csv").getInputStream(),
                    StandardCharsets.UTF_8))) {

            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",", -1);

                Driver driver = new Driver();
                driver.setDriverId(d[0]);
                driver.setName(d[1]);
                driver.setLicenceClass(d[2]);
                driver.setHazmatCertified(Boolean.parseBoolean(d[3]));
                driver.setDepot(d[4]);
                driver.setHoursDrivenToday(Double.parseDouble(d[5]));
                driver.setOnDuty(Boolean.parseBoolean(d[6]));
                driver.setRating(Double.parseDouble(d[7]));

                driverRepository.save(driver);
            }
        }
    }

    private void loadTrucks() throws Exception {
        if (truckRepository.count() > 0) return;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                    new ClassPathResource("data/trucks.csv").getInputStream(),
                    StandardCharsets.UTF_8))) {

            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] t = line.split(",", -1);

                Truck truck = new Truck();
                truck.setTruckId(t[0]);
                truck.setType(t[1]);
                truck.setCapacityKg(Double.parseDouble(t[2]));
                truck.setCapacityM3(Double.parseDouble(t[3]));
                truck.setGvwKg(Double.parseDouble(t[4]));
                truck.setRefrigerated(Boolean.parseBoolean(t[5]));
                truck.setHazmatApproved(Boolean.parseBoolean(t[6]));
                truck.setDepot(t[7]);
                truck.setStatus(t[8]);

                truckRepository.save(truck);
            }
        }
    }

    private void loadOrders() throws Exception {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                    new ClassPathResource("data/orders.csv").getInputStream(),
                    StandardCharsets.UTF_8))) {

            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] o = line.split(",", -1);

                if (orderRepository.existsById(o[0])) continue;

                Order order = new Order();
                order.setOrderId(o[0]);
                order.setCustomer(o[1]);
                order.setPickupLat(Double.parseDouble(o[2]));
                order.setPickupLon(Double.parseDouble(o[3]));
                order.setDropLat(Double.parseDouble(o[4]));
                order.setDropLon(Double.parseDouble(o[5]));
                order.setWeightKg(Double.parseDouble(o[6]));
                order.setVolumeM3(Double.parseDouble(o[7]));
                order.setTempControlled(Boolean.parseBoolean(o[8]));
                order.setHazmat(Boolean.parseBoolean(o[9]));
                order.setPriority(o[10]);
                order.setStatus("PENDING");

                orderRepository.save(order);
            }
        }
    }
}

