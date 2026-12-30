package com.joas.api_ai.book;

import org.springframework.util.MimeType;

import java.util.Arrays;
import java.util.HexFormat;
import java.util.Optional;

public enum ImageType {

    PNG("image/png", "89504e470d0a1a0a"),
    JPEG("image/jpeg", "ffd8ff"),
    WEBP("image/webp", "52494646........57454250"); // RIFF, 4 bytes de tamanho, WEBP

    private static final int LONGEST_SIGNATURE = 12;

    private final MimeType mimeType;
    private final String signature;

    ImageType(String mimeType, String signature) {
        this.mimeType = MimeType.valueOf(mimeType);
        this.signature = signature;
    }

    public MimeType mimeType() {
        return mimeType;
    }

    public static Optional<ImageType> detect(byte[] file) {
        String start = HexFormat.of().formatHex(file, 0, Math.min(file.length, LONGEST_SIGNATURE));
        return Arrays.stream(values())
                .filter(type -> start.matches(type.signature + ".*"))
                .findFirst();
    }
}
