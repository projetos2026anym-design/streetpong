package com.street.pong.service;

import com.street.pong.AbstractIntegrationIT;
import lombok.SneakyThrows;
import org.assertj.core.api.SoftAssertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;

public class FileStorageServiceIT extends AbstractIntegrationIT {

    @Autowired
    private FileStorageService fileStorageService;

    @Test
    public void resolveFull() {
        assertThat(fileStorageService.resolveFull("usuarios/foto.jpg").toString())
                .endsWith("usuarios/foto.jpg");
    }

    @Test
    public void detectContentType() {
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(fileStorageService.detectContentType(Paths.get("f.heic"))).isEqualTo("image/heic");
            s.assertThat(fileStorageService.detectContentType(Paths.get("f.heif"))).isEqualTo("image/heic");
            s.assertThat(fileStorageService.detectContentType(Paths.get("f.jpg"))).isEqualTo("image/jpeg");
            s.assertThat(fileStorageService.detectContentType(Paths.get("f.jpeg"))).isEqualTo("image/jpeg");
            s.assertThat(fileStorageService.detectContentType(Paths.get("f.png"))).isEqualTo("image/png");
            s.assertThat(fileStorageService.detectContentType(Paths.get("f.webp"))).isEqualTo("image/webp");
            s.assertThat(fileStorageService.detectContentType(Paths.get("f.xyz"))).isEqualTo("application/octet-stream");
        });
    }

    @Test
    public void deleteNull() {
        fileStorageService.delete(null);
    }

    @Test
    public void deleteArquivoInexistente() {
        fileStorageService.delete("nao/existe.jpg");
    }

    @SneakyThrows
    @Test
    public void storeJpeg() {
        MockMultipartFile file = new MockMultipartFile("file", "foto.jpg", "image/jpeg", new byte[]{0x01});
        String path = fileStorageService.store(file, "test-storage", "test-jpeg");

        assertThat(path).isEqualTo("test-storage/test-jpeg.jpg");
        assertThat(fileStorageService.resolveFull(path).toFile().exists()).isTrue();

        fileStorageService.delete(path);
        assertThat(fileStorageService.resolveFull(path).toFile().exists()).isFalse();
    }

    @SneakyThrows
    @Test
    public void storePng() {
        MockMultipartFile file = new MockMultipartFile("file", "foto.png", "image/png", new byte[]{0x01});
        String path = fileStorageService.store(file, "test-storage", "test-png");

        assertThat(path).isEqualTo("test-storage/test-png.png");
        fileStorageService.delete(path);
    }

    @SneakyThrows
    @Test
    public void storeHeic() {
        MockMultipartFile file = new MockMultipartFile("file", "foto.heic", "image/heic", new byte[]{0x01});
        String path = fileStorageService.store(file, "test-storage", "test-heic");

        assertThat(path).isEqualTo("test-storage/test-heic.heic");
        fileStorageService.delete(path);
    }

    @SneakyThrows
    @Test
    public void storeHeif() {
        MockMultipartFile file = new MockMultipartFile("file", "foto.heif", "image/heif", new byte[]{0x01});
        String path = fileStorageService.store(file, "test-storage", "test-heif");

        assertThat(path).isEqualTo("test-storage/test-heif.heic");
        fileStorageService.delete(path);
    }

    @SneakyThrows
    @Test
    public void storeWebp() {
        MockMultipartFile file = new MockMultipartFile("file", "foto.webp", "image/webp", new byte[]{0x01});
        String path = fileStorageService.store(file, "test-storage", "test-webp");

        assertThat(path).isEqualTo("test-storage/test-webp.webp");
        fileStorageService.delete(path);
    }

    @SneakyThrows
    @Test
    public void storeContentTypeDesconhecidoUsaExtensaoDoNome() {
        MockMultipartFile file = new MockMultipartFile("file", "documento.pdf", "application/pdf", new byte[]{0x01});
        String path = fileStorageService.store(file, "test-storage", "test-pdf");

        assertThat(path).isEqualTo("test-storage/test-pdf.pdf");
        fileStorageService.delete(path);
    }

    @SneakyThrows
    @Test
    public void storeContentTypeNuloUsaNome() {
        MockMultipartFile file = new MockMultipartFile("file", "foto.jpg", null, new byte[]{0x01});
        String path = fileStorageService.store(file, "test-storage", "test-null-ct");

        assertThat(path).isEqualTo("test-storage/test-null-ct.jpg");
        fileStorageService.delete(path);
    }

    @SneakyThrows
    @Test
    public void storeSemExtensaoRetornaBin() {
        MockMultipartFile file = new MockMultipartFile("file", "arquivo", null, new byte[]{0x01});
        String path = fileStorageService.store(file, "test-storage", "test-bin");

        assertThat(path).isEqualTo("test-storage/test-bin.bin");
        fileStorageService.delete(path);
    }
}
