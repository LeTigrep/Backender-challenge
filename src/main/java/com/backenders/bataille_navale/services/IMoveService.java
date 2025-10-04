package com.backenders.bataille_navale.services;

import com.backenders.bataille_navale.dto.response.ShotResDTO;

import java.util.Map;

public interface IMoveService {
    ShotResDTO shoot(Map<String, String> requestMap);
}
