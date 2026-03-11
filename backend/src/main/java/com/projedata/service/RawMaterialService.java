package com.projedata.service;

import com.projedata.dto.RawMaterialDTO;
import com.projedata.entity.RawMaterial;
import com.projedata.exception.ResourceNotFoundException;
import com.projedata.repository.ProductRawMaterialRepository;
import com.projedata.repository.RawMaterialRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class RawMaterialService {

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @Inject
    ProductRawMaterialRepository productRawMaterialRepository;

    public List<RawMaterialDTO.Response> listAll() {
        return rawMaterialRepository.listAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public RawMaterialDTO.Response findById(Long id) {
        RawMaterial rawMaterial = rawMaterialRepository.findById(id);
        if (rawMaterial == null) {
            throw new ResourceNotFoundException("Raw Material", id);
        }
        return toResponse(rawMaterial);
    }

    @Transactional
    public RawMaterialDTO.Response create(RawMaterialDTO.CreateRequest request) {
        RawMaterial rawMaterial = new RawMaterial(sanitize(request.name), request.stockQuantity);
        rawMaterialRepository.persist(rawMaterial);
        return toResponse(rawMaterial);
    }

    @Transactional
    public RawMaterialDTO.Response update(Long id, RawMaterialDTO.UpdateRequest request) {
        RawMaterial rawMaterial = rawMaterialRepository.findById(id);
        if (rawMaterial == null) {
            throw new ResourceNotFoundException("Raw Material", id);
        }
        rawMaterial.setName(sanitize(request.name));
        rawMaterial.setStockQuantity(request.stockQuantity);
        rawMaterialRepository.persist(rawMaterial);
        return toResponse(rawMaterial);
    }

    @Transactional
    public void delete(Long id) {
        RawMaterial rawMaterial = rawMaterialRepository.findById(id);
        if (rawMaterial == null) {
            throw new ResourceNotFoundException("Raw Material", id);
        }
        productRawMaterialRepository.deleteByRawMaterialId(id);
        rawMaterialRepository.delete(rawMaterial);
    }



    private String sanitize(String input) {
        if (input == null) return null;
        return input.replaceAll("<[^>]*>", "").trim();
    }



    private RawMaterialDTO.Response toResponse(RawMaterial rawMaterial) {
        return new RawMaterialDTO.Response(
                rawMaterial.getId(),
                rawMaterial.getName(),
                rawMaterial.getStockQuantity());
    }
}
