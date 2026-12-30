CREATE DATABASE HongTraGiaGia;
GO
USE HongTraGiaGia;
GO
CREATE TABLE branches(id INT IDENTITY PRIMARY KEY, name NVARCHAR(100) NOT NULL, address NVARCHAR(255) NOT NULL);
CREATE TABLE users(id INT IDENTITY PRIMARY KEY, email VARCHAR(120) NOT NULL UNIQUE, password_hash VARCHAR(100) NOT NULL,
  full_name NVARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL CHECK(role IN('CUSTOMER','STAFF','MANAGER','ADMIN')),
  branch_id INT NULL REFERENCES branches(id));
CREATE TABLE categories(id INT IDENTITY PRIMARY KEY, name NVARCHAR(80) NOT NULL);
CREATE TABLE products(id INT IDENTITY PRIMARY KEY, category_id INT NOT NULL REFERENCES categories(id),
  name NVARCHAR(120) NOT NULL, price DECIMAL(12,0) NOT NULL CHECK(price>=0), image_url VARCHAR(500) NULL, active BIT NOT NULL DEFAULT 1);
CREATE TABLE toppings(id INT IDENTITY PRIMARY KEY, name NVARCHAR(80) NOT NULL, price DECIMAL(12,0) NOT NULL);
CREATE TABLE branch_products(branch_id INT REFERENCES branches(id), product_id INT REFERENCES products(id),
  available BIT NOT NULL DEFAULT 1, PRIMARY KEY(branch_id,product_id));
CREATE TABLE orders(id INT IDENTITY PRIMARY KEY, user_id INT NOT NULL REFERENCES users(id), branch_id INT NOT NULL REFERENCES branches(id),
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK(status IN('PENDING','CONFIRMED','PREPARING','DELIVERING','COMPLETED','CANCELLED')),
  address NVARCHAR(255) NOT NULL, total DECIMAL(12,0) NOT NULL, created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME());
CREATE TABLE order_items(id INT IDENTITY PRIMARY KEY, order_id INT NOT NULL REFERENCES orders(id),
  product_id INT NOT NULL REFERENCES products(id), size CHAR(1) NOT NULL CHECK(size IN('M','L')),
  quantity INT NOT NULL CHECK(quantity>0), unit_price DECIMAL(12,0) NOT NULL);
CREATE TABLE order_item_toppings(order_item_id INT REFERENCES order_items(id), topping_id INT REFERENCES toppings(id),
  price DECIMAL(12,0) NOT NULL, PRIMARY KEY(order_item_id,topping_id));
GO
INSERT branches(name,address) VALUES (N'Chi nhánh Thủ Đức',N'Võ Văn Ngân, TP. Thủ Đức'),(N'Chi nhánh Quận 9',N'Lê Văn Việt, Quận 9');
INSERT categories(name) VALUES (N'Hồng trà'),(N'Trà sữa'),(N'Trà trái cây');
INSERT products(category_id,name,price) VALUES (1,N'Hồng trà đá',15000),(1,N'Hồng trà chanh',20000),
  (2,N'Trà sữa truyền thống',25000),(2,N'Hồng trà sữa trân châu',30000),(3,N'Trà đào cam sả',32000),(3,N'Trà vải',28000);
INSERT toppings(name,price) VALUES (N'Trân châu đen',5000),(N'Thạch trái cây',5000),(N'Kem cheese',10000);
INSERT branch_products(branch_id,product_id) SELECT b.id,p.id FROM branches b CROSS JOIN products p;
GO
