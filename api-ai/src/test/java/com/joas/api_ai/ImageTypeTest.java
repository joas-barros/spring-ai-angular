package com.joas.api_ai;

import com.joas.api_ai.book.ImageType;
import org.junit.jupiter.api.Test;

import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;

class ImageTypeTest {

    private static byte[] bytes(String hex) {
        return HexFormat.of().parseHex(hex);
    }

    @Test
    void recognizesEachFormat() {
        assertThat(ImageType.detect(bytes("89504e470d0a1a0a0000000d"))).contains(ImageType.PNG);
        assertThat(ImageType.detect(bytes("ffd8ffe000104a464946"))).contains(ImageType.JPEG);
        assertThat(ImageType.detect(bytes("524946461a00000057454250"))).contains(ImageType.WEBP);
    }

    @Test
    void rejectsOtherFiles() {
        assertThat(ImageType.detect("<html>".getBytes())).isEmpty();
        assertThat(ImageType.detect(new byte[0])).isEmpty();
    }
}