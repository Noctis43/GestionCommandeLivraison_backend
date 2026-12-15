package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.CreateProductRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateProductRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ProductResponse;
import com.TPE.GestionCommandeLivraison.entity.Produit;
import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import com.TPE.GestionCommandeLivraison.exception.ConflictException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.ProductMapper;
import com.TPE.GestionCommandeLivraison.repository.ProductRepository;
import com.TPE.GestionCommandeLivraison.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponse create(CreateProductRequest request) {
        if (productRepository.existsByCode(request.getCode())) {
            throw new ConflictException("Un produit existe déjà avec le code : " + request.getCode());
        }

        Produit produit = Produit.builder()
                .code(request.getCode())
                .nom(request.getNom())
                .description(request.getDescription())
                .categorie(request.getCategorie())
                .matiere(request.getMatiere())
                .prixUnitaireBase(request.getPrixUnitaireBase())
                .type(request.getType())
                .quantiteStock(request.getQuantiteStock())
                .poidsUnitaireKg(request.getPoidsUnitaireKg() != null ? request.getPoidsUnitaireKg() : 0.5)
                .volumeUnitaireM3(request.getVolumeUnitaireM3() != null ? request.getVolumeUnitaireM3() : 0.01)
                .build();

        Produit saved = productRepository.save(produit);
        return productMapper.toResponse(saved);
    }

    @Override
    public ProductResponse update(Long id, UpdateProductRequest request) {
        Produit produit = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé avec l'id : " + id));

        produit.setNom(request.getNom());
        produit.setDescription(request.getDescription());
        produit.setCategorie(request.getCategorie());
        produit.setMatiere(request.getMatiere());
        produit.setPrixUnitaireBase(request.getPrixUnitaireBase());
        produit.setType(request.getType());
        produit.setQuantiteStock(request.getQuantiteStock());
        if (request.getPoidsUnitaireKg() != null) {
            produit.setPoidsUnitaireKg(request.getPoidsUnitaireKg());
        }
        if (request.getVolumeUnitaireM3() != null) {
            produit.setVolumeUnitaireM3(request.getVolumeUnitaireM3());
        }

        Produit updated = productRepository.save(produit);
        return productMapper.toResponse(updated);
    }

    @Override
    public void delete(Long id) {
        Produit produit = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé avec l'id : " + id));

        if (produit.getLignesCommande() != null && !produit.getLignesCommande().isEmpty()) {
            throw new ConflictException("Impossible de supprimer le produit car il est référencé par des lignes de commande.");
        }

        productRepository.delete(produit);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Produit produit = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé avec l'id : " + id));
        return productMapper.toResponse(produit);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(Pageable pageable, String search, TypeProduit type) {
        return productRepository.searchProducts(search, type, pageable)
                .map(productMapper::toResponse);
    }
}
