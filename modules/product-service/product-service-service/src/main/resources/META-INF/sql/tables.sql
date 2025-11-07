create table Product_Product (
	productId LONG not null primary key,
	productName VARCHAR(75) null,
	description VARCHAR(75) null,
	price DOUBLE,
	category VARCHAR(75) null,
	imageUrl VARCHAR(75) null,
	status INTEGER,
	createDate DATE null,
	modifiedDate DATE null
);