package com.example.product.internal.resource.v1_0;

import com.example.product.dto.v1_0.Product;
import com.example.product.resource.v1_0.ProductResource;
import com.example.product.service.ProductLocalService;

import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.vulcan.pagination.Page;
import com.liferay.portal.vulcan.pagination.Pagination;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ServiceScope;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

/**
 * @author PC-BA-1
 */
@Component(
	properties = "OSGI-INF/liferay/rest/v1_0/product.properties",
	scope = ServiceScope.PROTOTYPE, service = ProductResource.class
)
//@Component(
//        property = {
//                "osgi.jaxrs.application.select=(osgi.jaxrs.name=ProductRest)",
//                "osgi.jaxrs.resource=true"
//        },
//        scope = ServiceScope.PROTOTYPE,
//        service = ProductResource.class
//)
public class ProductResourceImpl extends BaseProductResourceImpl {

    @Override
    public Page<Product> getProducts() throws Exception {
        // Lấy danh sách products
        List<com.example.product.model.Product> productModels =
                _productLocalService.getProducts(0, 1000);

        // Convert sang DTO
        List<Product> products = productModels.stream()
                .map(this::_toProductDTO)
                .collect(Collectors.toList());

        return Page.of(products);
    }

    @Override
    public Product getProduct(Long productId) throws Exception {
        com.example.product.model.Product productModel =
                _productLocalService.getProduct(productId);
        return _toProductDTO(productModel);
    }

    @Override
    public Product createProduct(Product product) throws Exception {
        // Tạo product mới
        long productId = counterLocalService.increment(
                com.example.product.model.Product.class.getName());
        com.example.product.model.Product productModel =
                _productLocalService.createProduct(productId);

        // Cập nhật thông tin từ DTO
        _updateProductFromDTO(productModel, product);

        // Set audit fields
        productModel.setCreateDate(new Date());
        productModel.setModifiedDate(new Date());

        // Lưu vào database
        com.example.product.model.Product savedProduct =
                _productLocalService.addProduct(productModel);
        return _toProductDTO(savedProduct);
    }

    @Override
    public Product updateProduct(Long productId, Product product) throws Exception {
        // Lấy product hiện tại
        com.example.product.model.Product productModel =
                _productLocalService.getProduct(productId);

        // Cập nhật thông tin từ DTO
        _updateProductFromDTO(productModel, product);

        // Cập nhật modified date
        productModel.setModifiedDate(new Date());

        // Update product
        com.example.product.model.Product updatedProduct =
                _productLocalService.updateProduct(productModel);
        return _toProductDTO(updatedProduct);
    }


    private Product _toProductDTO(com.example.product.model.Product productModel) {
        Product product = new Product();

        product.setProductId(productModel.getProductId());
        product.setProductName(productModel.getProductName());
        product.setDescription(productModel.getDescription());
        product.setPrice(productModel.getPrice());
        product.setCategory(productModel.getCategory());
        product.setImageUrl(productModel.getImageUrl());
        product.setStatus(productModel.getStatus());
        product.setCreateDate(productModel.getCreateDate());
        product.setModifiedDate(productModel.getModifiedDate());

        return product;
    }

    private void _updateProductFromDTO(
            com.example.product.model.Product productModel, Product product) {

        if (product.getProductName() != null) {
            productModel.setProductName(product.getProductName());
        }
        if (product.getDescription() != null) {
            productModel.setDescription(product.getDescription());
        }
        if (product.getPrice() != null) {
            productModel.setPrice(product.getPrice());
        }
        if (product.getCategory() != null) {
            productModel.setCategory(product.getCategory());
        }
        if (product.getImageUrl() != null) {
            productModel.setImageUrl(product.getImageUrl());
        }
        if (product.getStatus() != null) {
            productModel.setStatus(product.getStatus());
        }
    }

    @Reference
    private ProductLocalService _productLocalService;

    @Reference
    private com.liferay.counter.kernel.service.CounterLocalService counterLocalService;


    @GET
    @Path("/test")
    @Produces(MediaType.TEXT_PLAIN)
    public String test() {
        return "Product REST API is working! " + new Date();
    }

    @GET
    @Path("/health")
    @Produces(MediaType.APPLICATION_JSON)
    public String healthCheck() {
        return "{\"status\": \"OK\", \"timestamp\": \"" + new Date() + "\"}";
    }
}