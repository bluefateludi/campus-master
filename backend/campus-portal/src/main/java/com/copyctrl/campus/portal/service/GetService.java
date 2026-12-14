package com.copyctrl.campus.portal.service;

import com.copyctrl.campus.portal.dto.GetDTO;
import com.copyctrl.model.CampGet;

import java.util.List;

/**
 * @author:JH
 * @version:1.0
 */
public interface GetService {
    int add(CampGet get);
    List<GetDTO> findByGid(int gid);
}
