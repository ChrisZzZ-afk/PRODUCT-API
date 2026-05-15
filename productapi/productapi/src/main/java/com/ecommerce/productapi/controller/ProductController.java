/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ecommerce.productapi.controller;

import com.ecommerce.productapi.entity.Product;
import com.ecommerce.productapi.exception.ProductNotFoundException;
import com.ecommerce.productapi.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService service;

    @Operation(summary = "Listar productos")
    @ApiResponse(responseCode = "200", description = "Consulta exitosa")
    @GetMapping
    public Page<Product> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);

        return service.getAllProducts(pageable);
    }

    @Operation(summary = "Obtener producto por ID")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {

        return service.getProductById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Operation(summary = "Crear producto")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    @PostMapping
    public ResponseEntity<Product> createProduct(@Validated @RequestBody Product product) {

        Product savedProduct = service.saveProduct(product);

        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar producto")
    @ApiResponse(responseCode = "200", description = "Producto actualizado")
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id,
                                 @Validated @RequestBody Product product) {

        service.getProductById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        product.setId(id);

        return service.updateProduct(product);
    }

    @Operation(summary = "Eliminar producto")
    @ApiResponse(responseCode = "204", description = "Producto eliminado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {

        service.getProductById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        service.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }
}
