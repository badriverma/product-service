package com.shopsphere.product.controller;import com.shopsphere.product.dto.request.ProductAttributeRequestDto;import com.shopsphere.product.dto.response.ProductAttributeResponseDto;import com.shopsphere.product.service.ProductAttributeService;import com.shopsphere.product.util.ApiResponse;import jakarta.validation.Valid;import lombok.RequiredArgsConstructor;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/v1/attributes") @RequiredArgsConstructor public class ProductAttributeController {private final ProductAttributeService service;
 @PostMapping public ApiResponse<ProductAttributeResponseDto> create(@Valid @RequestBody ProductAttributeRequestDto r){return service.create(r);}
 @PutMapping("/{uuid}") public ApiResponse<ProductAttributeResponseDto> update(@PathVariable String uuid,@Valid @RequestBody ProductAttributeRequestDto r){return service.update(uuid,r);}
 @GetMapping("/{uuid}") public ApiResponse<ProductAttributeResponseDto> get(@PathVariable String uuid){return service.get(uuid);}
 @GetMapping public ApiResponse<List<ProductAttributeResponseDto>> list(@RequestParam(defaultValue="false") boolean activeOnly){return service.list(activeOnly);}
 @PatchMapping("/{uuid}/status") public ApiResponse<ProductAttributeResponseDto> status(@PathVariable String uuid,@RequestParam boolean active){return service.changeStatus(uuid,active);}
 @DeleteMapping("/{uuid}") public ApiResponse<Void> delete(@PathVariable String uuid){return service.delete(uuid);}}
