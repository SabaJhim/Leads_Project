# Online Storefront using Fake Store API

A simple, functional web application that displays products retrieved from FakeStoreAPI, allowing users to browse products by category and perform CRUD operations.

## Features

1. **Product Listing**: Fetch and display all products in a responsive grid view
2. **Product Details**: View detailed information about selected products (title, price, category, description, image)
3. **Add Product**: Create new product entries using POST requests
4. **Update Product**: Edit existing product information using PUT requests
5. **Delete Product**: Remove products using DELETE requests
6. **Category Filter**: Filter products by category (men's clothing, women's clothing, electronics, jewelry)

## Technology Stack

- **Frontend**: HTML, CSS, JavaScript
- **Backend**: Spring Boot 3.2.0
- **API**: [FakeStore API](https://fakestoreapi.com/)

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Getting Started

### 1. Clone or Download the Project

Navigate to the project directory:
```bash
cd Leads
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

Or run the main class `OnlineStorefrontApplication` from your IDE.

### 4. Access the Application

Open your browser and navigate to:
```
http://localhost:8080
```

## API Endpoints

The application provides the following REST API endpoints:

- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `GET /api/products/category/{category}` - Get products by category
- `GET /api/products/categories` - Get all categories
- `POST /api/products` - Create a new product
- `PUT /api/products/{id}` - Update an existing product
- `DELETE /api/products/{id}` - Delete a product

## Project Structure

```
.
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── onlinestore/
│       │           ├── OnlineStorefrontApplication.java
│       │           ├── config/
│       │           │   └── WebConfig.java
│       │           ├── controller/
│       │           │   ├── ProductController.java
│       │           │   └── ViewController.java
│       │           ├── model/
│       │           │   └── Product.java
│       │           └── service/
│       │               └── FakeStoreService.java
│       └── resources/
│           ├── application.properties
│           ├── static/
│           │   ├── css/
│           │   │   └── style.css
│           │   └── js/
│           │       └── app.js
│           └── templates/
│               └── index.html
├── pom.xml
└── README.md
```

## Usage

1. **View Products**: Click on "Products" in the navigation to see all available products
2. **Filter by Category**: Use the category dropdown to filter products
3. **View Details**: Click "View Details" on any product card to see full information
4. **Add Product**: Click "Add Product" in the navigation, fill out the form, and submit
5. **Edit Product**: Click "Edit" on any product card or in the product details modal
6. **Delete Product**: Click "Delete" on any product card or in the product details modal

## Notes

- The FakeStore API is a free service and may have rate limits
- Some operations (POST, PUT, DELETE) may not persist data as the API is read-only for certain endpoints
- The application includes error handling and loading states for better user experience

## License

This project is for educational purposes.

