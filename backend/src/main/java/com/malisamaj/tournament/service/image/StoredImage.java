package com.malisamaj.tournament.service.image;

/** Where an uploaded image ended up. Both values are saved in PostgreSQL. */
public record StoredImage(String url, String publicId) {
}
