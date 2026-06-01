package com.resume.campusbooking.service;

import com.resume.campusbooking.dto.VenueResponse;
import com.resume.campusbooking.repository.VenueRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class VenueService {
    private final VenueRepository venueRepository;

    public VenueService(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    @Cacheable(cacheNames = "venues", key = "(#keyword == null ? '' : #keyword) + ':' + (#type == null ? '' : #type)")
    public List<VenueResponse> search(String keyword, String type) {
        String normalizedKeyword = normalize(keyword);
        String normalizedType = normalize(type);
        return venueRepository.findAll().stream()
                .filter(venue -> normalizedType.isBlank() || normalize(venue.getType()).equals(normalizedType))
                .filter(venue -> normalizedKeyword.isBlank()
                        || normalize(venue.getName()).contains(normalizedKeyword)
                        || normalize(venue.getLocation()).contains(normalizedKeyword)
                        || normalize(venue.getDescription()).contains(normalizedKeyword))
                .map(VenueResponse::from)
                .toList();
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
