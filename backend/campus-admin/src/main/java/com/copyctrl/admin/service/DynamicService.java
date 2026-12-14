package com.copyctrl.admin.service;

import com.copyctrl.admin.dto.DynamicDTO;
import com.copyctrl.model.CampDynamic;

import java.util.List;

/**
 * @author:JH
 * @version:1.0
 */
public interface DynamicService {
    List<DynamicDTO> findAll();
}
