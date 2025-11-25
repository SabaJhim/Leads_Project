# How to Run the Online Storefront Application

## Prerequisites ✅
- ✅ Java 21 (you have it installed)
- ✅ Maven 3.9.10 (you have it installed)

## Step-by-Step Instructions

### Option 1: Using Maven (Recommended)

1. **Open Terminal/PowerShell** in the project directory (`E:\Z_Projects\Leads`)

2. **Build the project** (downloads dependencies and compiles):
   ```bash
   mvn clean install
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Wait for the application to start**. You'll see output like:
   ```
   Started OnlineStorefrontApplication in X.XXX seconds
   ```

5. **Open your browser** and navigate to:
   ```
   http://localhost:8080
   ```

### Option 2: Using an IDE (IntelliJ IDEA, Eclipse, VS Code)

1. **Open the project** in your IDE
2. **Locate the main class**: `src/main/java/com/onlinestore/OnlineStorefrontApplication.java`
3. **Right-click** on the class and select **"Run"** or **"Debug"**
4. **Open your browser** to `http://localhost:8080`

### Option 3: Run as JAR file

1. **Build the JAR**:
   ```bash
   mvn clean package
   ```

2. **Run the JAR**:
   ```bash
   java -jar target/online-storefront-1.0.0.jar
   ```

## Troubleshooting

### Port 8080 is already in use
If you get an error that port 8080 is busy:
- Change the port in `src/main/resources/application.properties`:
  ```
  server.port=8081
  ```
- Then access the app at `http://localhost:8081`

### Maven dependencies not downloading
- Check your internet connection
- Try: `mvn clean install -U` (forces update)

### Application won't start
- Make sure Java 17+ is installed (you have Java 21 ✅)
- Check that Maven is properly configured
- Review the error messages in the console

## What to Expect

Once running, you should see:
- A modern storefront interface
- Product cards displayed in a grid
- Navigation buttons for "Products" and "Add Product"
- Category filter dropdown
- Ability to view, add, edit, and delete products

## Stopping the Application

Press `Ctrl + C` in the terminal where the application is running.

