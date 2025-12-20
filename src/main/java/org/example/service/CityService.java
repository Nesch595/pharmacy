package org.example.service;

import org.example.entity.City;
import org.example.repository.CityRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CityService implements ICityService{
    private final CityRepository repository;

    public CityService(CityRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<City> findAll() { return repository.findAll(); }

    @Override
    public City findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("City not found"));
    }

    @Override
    public City save(City city) { return repository.save(city); }

    @Override
    public void delete(Long id) { repository.deleteById(id); }

    @Override
    public City update(Long id, City updatedCity) {
        City existingCity = findById(id);
        existingCity.setName(updatedCity.getName());
        existingCity.setRegion(updatedCity.getRegion());
        existingCity.setPopulation(updatedCity.getPopulation());
        return repository.save(existingCity);
    }
}
