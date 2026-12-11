package com.Project.ProjectC.model;

/**
 * Everything the browser needs to upload one video straight to Cloudinary.
 * The signature covers public_id, timestamp and type, so the browser cannot change them.
 */
public record MediaUploadSignatureDTO(
        String uploadUrl,
        String apiKey,
        long timestamp,
        String signature,
        String publicId,
        String type,
        long maxBytes,
        int maxSeconds) {}
