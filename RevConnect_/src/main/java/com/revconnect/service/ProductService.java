package com.revconnect.service;

import com.revconnect.dao.ProductDAO;
import com.revconnect.model.Product;

import java.util.List;

public class ProductService {

    private ProductDAO productDAO;

    public ProductService() {
        this.productDAO = new ProductDAO();
    }

    public ProductService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    public List<Product> getProductsByBusiness(int businessId) {
        return productDAO.getProductsByBusiness(businessId);
    }

    public boolean createProduct(Product product) {
        return productDAO.createProduct(product);
    }

    public boolean isProductUsed(int productId) {
        return productDAO.isProductUsed(productId);
    }

    public boolean updateProduct(Product product) {
        return productDAO.updateProduct(product);
    }

    public boolean deleteProduct(int productId, int businessId) {
        return productDAO.deleteProduct(productId, businessId);
    }

}
