package org.example.controller.customer;

import org.example.entity.City;
import org.example.service.CityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth/cities")
public class CityController {
    private final CityService service;

    public CityController(CityService service) {
        this.service = service;
    }

    @GetMapping
    public List<City> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public City getOne(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public City create(@RequestBody City city) {
        return service.save(city);
    }

    @PutMapping("/{id}")
    public City update(@PathVariable Long id, @RequestBody City city) {
        return service.update(id, city);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}