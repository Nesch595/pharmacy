package org.example.service;

import org.example.entity.City;

import java.util.List;

public interface ICityService {
    List<City> findAll();
    City findById(Long id);
    City save(City city);
    void delete(Long id);
    City update(Long id, City updatedCity);
}
