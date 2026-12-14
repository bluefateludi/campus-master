package com.copyctrl.campus.portal.service;

import com.copyctrl.campus.portal.dto.FoundDTO;
import com.copyctrl.model.CampFound;

import java.util.List;
import java.util.Map;

/**
 * @author:JH
 * @version:1.0
 */
public interface FoundService {
    int add(CampFound found);
    int delete(Integer id);
    int update(CampFound found);
    Map findAll(int uid);
    List<FoundDTO> findByUid(Integer id);
    List<FoundDTO> findNotFound();
}
