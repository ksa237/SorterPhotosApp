package ru.ksa.sortphoto.service;

import org.springframework.stereotype.Service;
import ru.ksa.sortphoto.controller.SortController;
import ru.ksa.sortphoto.repository.SortRepository;

@Service
public class SortService {

    private SortRepository sortRepository;

    public SortService(SortRepository sortRepository) {
        this.sortRepository = sortRepository;
    }

    public void processAllPhotos(String photoPath) {

        sortRepository.processAllPhotoFromPath(photoPath);

    }
}
