CREATE DATABASE QuanLyQuanCafe
GO

USE QuanLyQuanCafe
GO

-- Food
-- Table
-- FoodCategory
-- Account
-- Bill
-- BillInfo

CREATE TABLE TableFood
(
	id INT IDENTITY PRIMARY KEY,
	name NVARCHAR(100) NOT NULL DEFAULT N'Bàn chưa có tên',
	status NVARCHAR(100) NOT NULL DEFAULT N'Trống'	-- Trống || Có người
)
GO

CREATE TABLE Account
(
	UserName NVARCHAR(100) PRIMARY KEY,	
	DisplayName NVARCHAR(100) NOT NULL DEFAULT N'Kter',
	PassWord NVARCHAR(1000) NOT NULL DEFAULT 0,
	Type INT NOT NULL  DEFAULT 0 -- 1: admin && 0: staff
)
GO

CREATE TABLE FoodCategory
(
	id INT IDENTITY PRIMARY KEY,
	name NVARCHAR(100) NOT NULL DEFAULT N'Chưa đặt tên'
)
GO

CREATE TABLE Food
(
	id INT IDENTITY PRIMARY KEY,
	name NVARCHAR(100) NOT NULL DEFAULT N'Chưa đặt tên',
	idCategory INT NOT NULL,
	price FLOAT NOT NULL DEFAULT 0
	
	FOREIGN KEY (idCategory) REFERENCES dbo.FoodCategory(id)
)
GO


CREATE TABLE Bill (
    id INT IDENTITY PRIMARY KEY,
    DateCheckIn DATETIME NOT NULL DEFAULT GETDATE(),
    DateCheckOut DATETIME,
    idTable INT NOT NULL,
    createdBy NVARCHAR(100),
    status INT NOT NULL DEFAULT 0, -- 0: chưa thanh toán, 1: đã thanh toán
    totalAmount FLOAT DEFAULT 0,
    discount INT DEFAULT 0,
    FOREIGN KEY (idTable) REFERENCES TableFood(id),
    FOREIGN KEY (createdBy) REFERENCES Account(UserName)
);
GO

CREATE TABLE BillInfo (
    id INT IDENTITY PRIMARY KEY,
    idBill INT NOT NULL,
    idFood INT NOT NULL,
    count INT NOT NULL DEFAULT 1,
    priceAtOrderTime FLOAT NOT NULL, -- lưu giá tại thời điểm đặt
    FOREIGN KEY (idBill) REFERENCES Bill(id),
    FOREIGN KEY (idFood) REFERENCES Food(id)
);
GO

INSERT INTO dbo.Account
		(UserName,
		DisplayName,
		PassWord,
		Type
		)
VALUES (N'TRONGHIEU',
		N'HIEU',
		N'1',
		1
		)
INSERT INTO dbo.Account
		(UserName,
		DisplayName,
		PassWord,
		Type
		)
VALUES (N'STAFF',
		N'STAFF',
		N'1',
		0
		)
UPDATE Account
SET PassWord = '6b86b273ff34fce19d6b804eff5a3f5747ada4eaa22f1d49c01e52ddb7875b4b'
WHERE UserName = 'TRONGHIEU';

UPDATE Account
SET PassWord = '6b86b273ff34fce19d6b804eff5a3f5747ada4eaa22f1d49c01e52ddb7875b4b'
WHERE UserName = 'STAFF';
INSERT FoodCategory 
		(name)
VALUES  (N' Cà phê')
INSERT FoodCategory 
		(name)
VALUES  (N' Ăn vặt')
INSERT FoodCategory 
		(name)
VALUES  (N' Trà')
INSERT FoodCategory 
		(name)
VALUES  (N' Nước ngọt')
INSERT FoodCategory 
		(name)
VALUES  (N' Tráng miệng')
SELECT * FROM FoodCategory
INSERT Food
		(name, idCategory, price)
VALUES  (N' Cà phê đen', 6, 12000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Cà phê sữa', 6, 15000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Cà phê sữa Sài Gòn', 6, 18000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Cá viên chiên mắm', 7, 30000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Khoai lang lắc', 7, 20000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Mỳ cay Hàn Quốc', 7, 35000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Trà nhiệt đới', 8, 27000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Lục trà hoa lài', 8, 32000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Trà đào cam sả', 8, 30000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Sting', 9, 8000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' 7UP', 9, 8000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Fanta', 9, 8000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Panna cotta', 10, 10000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Bánh bông lan', 10, 10000)
INSERT Food
		(name, idCategory, price)
VALUES  (N' Trái cây tô', 10, 20000)
ALTER TABLE Bill ADD totalAmount FLOAT DEFAULT 0;
SELECT id FROM TableFood;
-- Thêm 16 bàn nếu chưa có
DECLARE @i INT = 1
WHILE @i <= 16
BEGIN
    INSERT INTO TableFood(name, status) 
    VALUES (N'Bàn ' + CAST(@i AS NVARCHAR), N'Trống')
    SET @i = @i + 1
END
SELECT * FROM Bill 
WHERE status = 1 AND DateCheckOut BETWEEN '2025-05-01' AND '2025-05-31';
SELECT id, name, status FROM TableFood;
ALTER TABLE TableFood
ALTER COLUMN status NVARCHAR(100);
UPDATE TableFood SET status = N'Trống' WHERE status LIKE '%Tr?%';
SELECT * FROM Account WHERE UserName = 'VANTIEN1';
SELECT * FROM Account WHERE UserName = 'VANTIEN' AND PassWord = '1234';
