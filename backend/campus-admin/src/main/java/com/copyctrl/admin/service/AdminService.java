package com.copyctrl.admin.service;

import com.copyctrl.model.CampAdmin;

/**
 * @author:JH
 * @version:1.0
 */
public interface AdminService {
    CampAdmin login(CampAdmin admin);
    int register(CampAdmin admin);

    int updateAdmin(CampAdmin admin);
}
