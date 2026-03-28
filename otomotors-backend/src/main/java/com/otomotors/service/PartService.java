package com.otomotors.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.otomotors.domain.CarPart;
import com.otomotors.repository.CarPartRepository;

@Service
public class PartService {

	private final CarPartRepository carPartRepository;

	public PartService(CarPartRepository carPartRepository) {
		this.carPartRepository = carPartRepository;
	}

	public Page<CarPart> findAll(Pageable pageable) {
		return carPartRepository.findAll(pageable);
	}

	public Optional<CarPart> findById(long id) {
		return carPartRepository.findById(id);
	}
}
