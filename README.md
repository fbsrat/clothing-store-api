
# 🛍️ Clothing Store API

It connects my clothing store website to MySQL.

The API handles everything from product search to checkout.

---

## ✨ What the API does

### 🔎 **Product search**

- Filter by category, price, and color.

### 👤 **Customer accounts**

- Register for an account.

- Sign in with your username and password.

- Update your profile.

### 🛒 **Shopping cart**

- Add products to your cart.

- Change item quantities.

- View your total.

### 📦 **Checkout**

- The API saves the order and its items.

- It clears the cart in the same transaction.

### 🛡️ **Admin tools**

- Manage products and categories.

- Update stock levels.

---

## 🛠️ Tech stack

- **Language:** Java 17

- **Framework:** Spring Boot 4.0.2

- **Database:** MySQL

- **Data access:** Spring Data JPA

- **Security:** Spring Security

- **Login tokens:** JSON Web Tokens (JWT)

- **Build tool:** Maven

- **IDE:** IntelliJ IDEA

- **Database tools:** MySQL Workbench

- **API testing:** Insomnia

- **Test framework:** JUnit 5

- **API test tool:** MockMvc

- **Test database:** H2

---

## 🚀 Run the project locally

### 1. Open the backend

Install these tools first:

- Git

- JDK 17

- MySQL

Clone the `master` branch to get the backend code:

```bash
git clone --branch master https://github.com/fbsrat/clothing-store-api.git
cd clothing-store-api
```

Open the `clothing-store-api` folder in IntelliJ as a Maven project.

### 2. Set up MySQL

> ⚠️ **Back up your data first.**
>
> The setup script deletes and recreates the `clothingstore` database.
>
> This removes saved carts and orders.

- Start MySQL.

- In MySQL Workbench, open [create_database_clothingstore.sql](https://github.com/fbsrat/clothing-store-api/blob/master/database/create_database_clothingstore.sql).

- Run the script once to create the tables and sample catalog.

**Default database connection**

```text
jdbc:mysql://localhost:3306/clothingstore
```

### 3. Configure IntelliJ

Open **Run → Edit Configurations**.

Select `ECommerceApplication`.

Set these environment variables:

- `SPRING_DATASOURCE_USERNAME` — Your MySQL username.

- `SPRING_DATASOURCE_PASSWORD` — Your MySQL password.

- `JWT_SECRET` — A private Base64 key generated from at least 32 random bytes.

### 4. Start the API

Run `ECommerceApplication` in IntelliJ.

Check the connection at [http://localhost:8080/products](http://localhost:8080/products).

You should see a list of products in JSON.

### 💻 Alternative: Start from the terminal

Set the same environment variables in your terminal first.

Run the command for your system from the project folder.

**Windows PowerShell**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS or Linux**

```bash
sh ./mvnw spring-boot:run
```

---

## 🧭 Try the API in Insomnia

### 🔎 Find white shoes for $90 or less

No login is required for product searches.

```http
GET http://localhost:8080/products?cat=3&maxPrice=90&subCategory=White
```

### 🔐 Sign in

Send a `POST` request to `http://localhost:8080/login`.

Choose **Body → JSON**.

Enter your test account details:

```json
{
  "username": "your-username",
  "password": "your-password"
}
```

Copy the returned token into **Auth → Bearer Token**.

Use it for each cart and checkout request.

### 👤 Customer sign-in

**On the website**

- Open the store and select **Login**.

- Enter your customer username and password.

- Select **Login** to sign in.

The website sends your details to `POST /login`.

The API returns a JSON Web Token (JWT) when your login succeeds.

The website sends your token automatically for these actions:

- Opening your cart.

- Updating your profile.

- Placing an order.

**In Insomnia**

- Select `POST`.

- Enter `http://localhost:8080/login`.

- Open **Body → JSON**.

- Replace the placeholders below with your customer login details.

- Select **Send**.

```json
{
  "username": "your-customer-username",
  "password": "your-customer-password"
}
```

A successful login returns `200 OK`.

Use the customer token with `GET /cart` to see that customer's cart.

### 🛡️ Administrator sign-in

Use an existing administrator account with the `ROLE_ADMIN` role.

There is no separate admin login URL.

- Select `POST` in Insomnia.

- Enter `http://localhost:8080/login`.

- Open **Body → JSON**.

- Enter the administrator's username and password.

- Select **Send**.

```json
{
  "username": "your-admin-username",
  "password": "your-admin-password"
}
```

Copy the new token from the administrator's response.

Use this token for product and category changes.

### 🔑 How to use the token in Insomnia

1. Open the successful login response.

2. Find the `token` field in the JSON body.

3. Copy only the token value without quotation marks.

4. Open the request you want to send.

5. Select **Auth → Bearer Token**.

6. Paste the token into the **Token** field.

7. Select **Send**.

Insomnia adds the `Bearer` prefix automatically.

If you switch accounts, sign in again.

Replace the old token with the new one.

If the token expires, sign in again to get a fresh one.

> 🔒 **Keep tokens private.**
>
> Keep real tokens and passwords out of GitHub.
>
> Do not show them in screenshots or shared examples.

### 🚦 Who can change the catalog?

**Only accounts with `ROLE_ADMIN` can change the catalog.**

- Add, update, or delete products.

- Add, update, or delete categories.

#### 🌐 Public visitors

- Browse products.

- Browse categories.

#### 👤 Customers

- Update their own profiles.

- Manage their own carts.

- Place orders.

#### 🛡️ Administrators

- Edit product details.

- Change prices.

- Update stock.

- Manage categories.

The backend checks the account's role before allowing a catalog change.

Customers cannot change the catalog.

The API should return `403 Forbidden` for those requests.

> ⚠️ **Registration security**
>
> The current registration endpoint accepts a role from the request.
>
> Before deployment, the server should assign `ROLE_USER` to new customers.
>
> Only a trusted administrator should be able to grant admin access.

### 🛒 Update the cart

**Step 1: Add product 1 to your cart.**

```http
POST http://localhost:8080/cart/products/1
```

No request body is needed.

**Step 2: Set the quantity to four.**

```http
PUT http://localhost:8080/cart/products/1
```

Choose **Body → JSON**.

Send this request body:

```json
{
  "quantity": 4
}
```

**Step 3: Check that the change was saved.**

```http
GET http://localhost:8080/cart
```

Look for `"quantity": 4` under product 1.

> 💡 **Check the website**
>
> Sign in with the same account.
>
> Reopen **View Cart** before checkout.

### 📦 Place an order

```http
POST http://localhost:8080/orders
```

No request body is needed.

The API returns `201 Created` after a successful checkout.

The cart is now empty.

---

## 🔗 API endpoints

### 🌐 Public

- `POST /register` — Create an account.

- `POST /login` — Get a login token.

- `GET /products` — Browse or filter products.

- `GET /products/{id}` — View a product.

- `GET /categories` — List categories.

- `GET /categories/{id}` — View a category.

- `GET /categories/{id}/products` — Browse products in a category.

### 👤 Signed-in shoppers

- `GET /profile` — View your profile.

- `PUT /profile` — Update your profile.

- `GET /cart` — View your cart.

- `POST /cart/products/{productId}` — Add one item.

- `PUT /cart/products/{productId}` — Change the quantity.

- `DELETE /cart` — Clear the cart.

- `POST /orders` — Place an order.

### 🛡️ Administrators

- `POST /products` — Create a product.

- `PUT /products/{id}` — Update a product.

- `DELETE /products/{id}` — Delete a product.

- `POST /categories` — Create a category.

- `PUT /categories/{id}` — Update a category.

- `DELETE /categories/{id}` — Delete a category.

---

## 🐞 Bugs I fixed

### Missing search results

**Problem:**

Shoppers could miss products that were not marked as featured.

**Fix:**

The search now includes every product that matches the selected filters.

### Stock changes did not save

**Problem:**

An update could return success without changing the stock in MySQL.

**Fix:**

The product service now copies the new stock value before saving.

---

## 🧪 Integration tests

### **Product lookup**

- Checks that a product has the expected price.

### **Show All**

- Compares search results with all product IDs in the test database.

### **Cart updates**

- The test clears JPA’s in-memory cache.

- A fresh `GET /cart` must return the saved quantity.

### Run the tests

**Windows PowerShell**

```powershell
.\mvnw.cmd test
```

**macOS or Linux**

```bash
sh ./mvnw test
```

---

## 📁 Project structure

```text
clothing-store-api/
├── database/
│   └── create_database_clothingstore.sql
├── src/
│   ├── main/
│   │   ├── java/org/yearup/
│   │   │   ├── ECommerceApplication.java
│   │   │   ├── controllers/
│   │   │   ├── models/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/org/yearup/repository/
│       │   ├── ProductRepositoryTest.java
│       │   ├── ProductShowAllProductsTest.java
│       │   └── ShoppingCartUpdateTest.java
│       └── resources/
│           └── test-insert-data.sql
├── mvnw
├── mvnw.cmd
├── openapi.yaml
└── pom.xml
```

The Java source code is in `src/main/java/org/yearup`.

- `controllers` — Receive requests and return responses.

- `service` — Apply rules for search, cart updates, and checkout.

- `repository` — Read and save database records.

- `models` — Represent products, customers, carts, and orders.

- `security` — Check tokens and permissions.

**Request flow**

1. The client sends a request.

2. The controller receives it.

3. The service checks the business rules.

4. The repository reads or saves data in MySQL.

---

## 💡 Common errors

### **400 Bad Request**

- Use a quantity of at least one.

- Add an item before checkout.

### **401 Unauthorized**

- Check your username and password.

- Sign in again for a fresh token.

### **404 Not Found**

- Check the product ID.

- Confirm the item is in your cart before updating it.

---

## 🌱 Next improvements

### **Save selected sizes**

- Shoppers can select a size on the website.

- The backend does not yet save sizes in carts or orders.

### **Restrict registration roles**

- Assign the customer role on the server instead of accepting it from the request.

---

**Author:** [@fbsrat](https://github.com/fbsrat)
