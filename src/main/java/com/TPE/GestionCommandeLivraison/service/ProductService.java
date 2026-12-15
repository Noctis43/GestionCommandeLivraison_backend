package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.CreateProductRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateProductRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ProductResponse;
import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    ProductResponse create(CreateProductRequest request);

    ProductResponse update(Long id, UpdateProductRequest request);

    void delete(Long id);

    ProductResponse findById(Long id);

    Page<ProductResponse> findAll(Pageable pageable, String search, TypeProduit type);
}
