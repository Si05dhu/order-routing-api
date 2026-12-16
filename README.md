# Order Routing API

## Project Overview
Order Routing API is a Java Spring Boot application designed to manage orders, drivers, trucks, and delivery assignments.

The application provides REST APIs to manage order information and assign suitable drivers and trucks for order delivery.

## Technologies Used
- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- REST API
- Postman

## Key Features
- Order management
- Driver management
- Truck management
- Order assignment and routing
- RESTful API endpoints
- Database integration using MySQL
- CSV-based initial data loading

## Project Structure

```text
order-routing-api/
├── src/main/java/
│   └── com/furnishka/orderrouting/
│       ├── controller/
│       ├── dto/
│       ├── entity/
│       ├── repository/
│       ├── service/
│       └── OrderRoutingApplication.java
├── src/main/resources/
│   ├── data/
│   │   ├── drivers.csv
│   │   ├── orders.csv
│   │   └── trucks.csv
│   └── application-example.properties
├── pom.xml
└── README.md
```

## Database Configuration

1. Install MySQL.
2. Create a database named `order_routing_db`.
3. Copy `application-example.properties` to `application.properties`.
4. Update your MySQL username and password in `application.properties`.

## How to Run

1. Clone this repository.
2. Import the project into Eclipse as a Maven project.
3. Configure MySQL database credentials.
4. Update Maven dependencies.
5. Run `OrderRoutingApplication.java`.
6. The application starts on port `8081`.

## API Testing
Use Postman to test the REST API endpoints.

Base URL:

```text
http://localhost:8081
```

## Author
Sindhu K V
