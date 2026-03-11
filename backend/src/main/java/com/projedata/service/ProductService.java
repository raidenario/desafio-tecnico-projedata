package com.projedata.service;

import com.projedata.dto.ProductDTO;
import com.projedata.dto.ProductRawMaterialDTO;
import com.projedata.entity.Product;
import com.projedata.entity.ProductRawMaterial;
import com.projedata.entity.RawMaterial;
import com.projedata.exception.ResourceNotFoundException;
import com.projedata.repository.ProductRawMaterialRepository;
import com.projedata.repository.ProductRepository;
import com.projedata.repository.RawMaterialRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProductService {

    @Inject
    ProductRepository productRepository;

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @Inject
    ProductRawMaterialRepository productRawMaterialRepository;

    public List<ProductDTO.Response> listAll() {
        return productRepository.listAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ProductDTO.Response findById(Long id) {
        Product product = productRepository.findById(id);
        if (product == null) {
            throw new ResourceNotFoundException("Product", id);
        }
        return toResponse(product);
    }

    @Transactional
    public ProductDTO.Response create(ProductDTO.CreateRequest request) {
        Product product = new Product(sanitize(request.name), request.value);
        productRepository.persist(product);

        if (request.rawMaterials != null && !request.rawMaterials.isEmpty()) {
            for (ProductDTO.RawMaterialInput input : request.rawMaterials) {
                RawMaterial rm = rawMaterialRepository.findById(input.rawMaterialId);
                if (rm != null) {
                    ProductRawMaterial prm = new ProductRawMaterial(product, rm, input.quantity);
                    productRawMaterialRepository.persist(prm);
                }
            }
        }

        return toResponse(product);
    }

    @Transactional
    public ProductDTO.Response update(Long id, ProductDTO.UpdateRequest request) {
        Product product = productRepository.findById(id);
        if (product == null) {
            throw new ResourceNotFoundException("Product", id);
        }
        product.setName(sanitize(request.name));
        product.setValue(request.value);
        productRepository.persist(product);
        return toResponse(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findById(id);
        if (product == null) {
            throw new ResourceNotFoundException("Product", id);
        }
        productRepository.delete(product);
    }



    private String sanitize(String input) {
        if (input == null) return null;
        return input.replaceAll("<[^>]*>", "").trim();
    }



    public List<ProductDTO.RawMaterialAssociation> listRawMaterials(Long productId) {
        Product product = productRepository.findById(productId);
        if (product == null) {
            throw new ResourceNotFoundException("Product", productId);
        }
        return productRawMaterialRepository.findByProductId(productId).stream()
                .map(this::toAssociationResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductRawMaterialDTO.Response addRawMaterial(Long productId, ProductRawMaterialDTO.AddRequest request) {
        Product product = productRepository.findById(productId);
        if (product == null) {
            throw new ResourceNotFoundException("Product", productId);
        }

        RawMaterial rawMaterial = rawMaterialRepository.findById(request.rawMaterialId);
        if (rawMaterial == null) {
            throw new ResourceNotFoundException("Raw Material", request.rawMaterialId);
        }


        ProductRawMaterial existing = productRawMaterialRepository
                .findByProductIdAndRawMaterialId(productId, request.rawMaterialId);
        if (existing != null) {
            throw new IllegalArgumentException(
                    "Raw material '" + rawMaterial.getName() + "' is already associated with this product");
        }

        ProductRawMaterial prm = new ProductRawMaterial(product, rawMaterial, request.quantity);
        productRawMaterialRepository.persist(prm);

        return new ProductRawMaterialDTO.Response(
                prm.getId(), product.getId(), product.getName(),
                rawMaterial.getId(), rawMaterial.getName(), prm.getQuantity());
    }

    @Transactional
    public ProductRawMaterialDTO.Response updateRawMaterialAssociation(Long productId, Long associationId,
                                                                       ProductRawMaterialDTO.UpdateRequest request) {
        ProductRawMaterial prm = productRawMaterialRepository.findById(associationId);
        if (prm == null || !prm.getProduct().getId().equals(productId)) {
            throw new ResourceNotFoundException("Product-RawMaterial association", associationId);
        }

        prm.setQuantity(request.quantity);
        productRawMaterialRepository.persist(prm);

        return new ProductRawMaterialDTO.Response(
                prm.getId(), prm.getProduct().getId(), prm.getProduct().getName(),
                prm.getRawMaterial().getId(), prm.getRawMaterial().getName(), prm.getQuantity());
    }

    @Transactional
    public void removeRawMaterial(Long productId, Long associationId) {
        ProductRawMaterial prm = productRawMaterialRepository.findById(associationId);
        if (prm == null || !prm.getProduct().getId().equals(productId)) {
            throw new ResourceNotFoundException("Product-RawMaterial association", associationId);
        }
        productRawMaterialRepository.delete(prm);
    }



    private ProductDTO.Response toResponse(Product product) {
        List<ProductDTO.RawMaterialAssociation> materials = product.getRawMaterials().stream()
                .map(this::toAssociationResponse)
                .collect(Collectors.toList());

        return new ProductDTO.Response(product.getId(), product.getName(), product.getValue(), materials);
    }

    private ProductDTO.RawMaterialAssociation toAssociationResponse(ProductRawMaterial prm) {
        return new ProductDTO.RawMaterialAssociation(
                prm.getId(),
                prm.getRawMaterial().getId(),
                prm.getRawMaterial().getName(),
                prm.getQuantity());
    }
}
