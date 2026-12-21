package com.lunea.service;

import com.lunea.dao.BrandDAO;
import com.lunea.dto.BrandDTO;
import com.lunea.dto.BrandFormDTO;
import com.lunea.entity.BrandEntity;
import com.lunea.exception.NotFoundException;
import java.util.ArrayList;
import java.util.List;

public class BrandService {
    public List<BrandDTO> findAll() {
        List<BrandDTO> brands = new ArrayList<>();
        for (BrandEntity brand : BrandDAO.findAll()) {
            brands.add(toDTO(brand));
        }
        return brands;
    }

    public BrandDTO getById(Long id) {
        return toDTO(requireBrand(id));
    }

    public Long create(BrandFormDTO form) {
        BrandEntity brand = new BrandEntity(form.getName(), form.getOrigin(), form.getLogoUrl(), form.getDescription());
        BrandDAO.insert(brand);
        return brand.getId();
    }

    public void update(Long id, BrandFormDTO form) {
        BrandEntity brand = requireBrand(id);
        brand.update(form.getName(), form.getOrigin(), form.getLogoUrl(), form.getDescription());
        BrandDAO.update(brand);
    }

    public void delete(Long id) {
        BrandDAO.delete(requireBrand(id));
    }

    private BrandEntity requireBrand(Long id) {
        BrandEntity brand = id == null ? null : BrandDAO.findById(id);
        if (brand == null) {
            throw new NotFoundException("Không tìm thấy thương hiệu");
        }
        return brand;
    }

    private BrandDTO toDTO(BrandEntity brand) {
        return new BrandDTO(brand.getId(), brand.getName(), brand.getOrigin(), brand.getLogoUrl(), brand.getDescription());
    }
}
