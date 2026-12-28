package com.lunea.controller.client;

import com.lunea.util.ProductImageStorage;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;

@WebServlet("/media/*")
public final class ProductMediaController extends HttpServlet {
    private final ProductImageStorage storage = new ProductImageStorage();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String pathInfo = request.getPathInfo();
        Path file = storage.resolve(pathInfo == null ? null : pathInfo.substring(1));
        if (file == null || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String filename = file.getFileName().toString();
        String extension = filename.substring(filename.lastIndexOf('.') + 1);
        try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            response.setContentType("image/" + ("jpg".equals(extension) ? "jpeg" : extension));
            response.setContentLengthLong(Files.size(file));
            input.transferTo(response.getOutputStream());
        }
    }
}
