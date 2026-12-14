package com.copyctrl.campus.portal.service;

import com.copyctrl.model.CampAddress;

import java.util.List;

/**
 * @author:JH
 * @version:1.0
 */
public interface AddressService {
    int addAddress(CampAddress address);
    int deleteAddress(Integer address);
    List<CampAddress> findAllCampAddresses(Integer uid);
}
